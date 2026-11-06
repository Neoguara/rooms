package com.neoguara.rooms.event.application.usecases;

import com.neoguara.rooms.event.application.dtos.CancelEventChange;
import com.neoguara.rooms.event.application.dtos.ChangeScope;
import com.neoguara.rooms.event.application.dtos.CreateEventChange;
import com.neoguara.rooms.event.application.dtos.EventChangeRequest;
import com.neoguara.rooms.event.application.dtos.EventRequestResponse;
import com.neoguara.rooms.event.application.dtos.ReactivateEventChange;
import com.neoguara.rooms.event.application.dtos.SubmitEventRequest;
import com.neoguara.rooms.event.application.dtos.UpdateEventChange;
import com.neoguara.rooms.event.application.mappers.EventRequestMapper;
import com.neoguara.rooms.event.application.ports.EventChangeItemRepositoryPort;
import com.neoguara.rooms.event.application.ports.EventRepositoryPort;
import com.neoguara.rooms.event.application.ports.EventRequestRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Event;
import com.neoguara.rooms.event.domain.entities.EventChangeItem;
import com.neoguara.rooms.event.domain.entities.EventRequest;
import com.neoguara.rooms.event.domain.enums.EventStatus;
import com.neoguara.rooms.event.domain.services.EventRequestConflicts;
import com.neoguara.rooms.event.domain.services.OccurrenceShift;
import com.neoguara.rooms.event.domain.services.RecurrenceExpander;
import com.neoguara.rooms.event.domain.services.RoomOccupancy;
import com.neoguara.rooms.event.domain.valueobjects.EventId;
import com.neoguara.rooms.event.domain.valueobjects.EventRequestId;
import com.neoguara.rooms.event.domain.valueobjects.EventSnapshot;
import com.neoguara.rooms.event.domain.valueobjects.RecurrenceRule;
import com.neoguara.rooms.event.domain.valueobjects.RoomId;
import com.neoguara.rooms.event.domain.valueobjects.SeriesId;
import com.neoguara.rooms.event.domain.valueobjects.UserId;
import com.neoguara.rooms.shared.domain.exceptions.InvalidStateException;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import com.neoguara.rooms.shared.domain.validation.Notification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RequestEventChangesUseCase {

    private final EventRepositoryPort eventRepository;
    private final EventRequestRepositoryPort eventRequestRepository;
    private final EventChangeItemRepositoryPort changeItemRepository;
    private final RoomOccupancy roomOccupancy;

    public RequestEventChangesUseCase(
            EventRepositoryPort eventRepository,
            EventRequestRepositoryPort eventRequestRepository,
            EventChangeItemRepositoryPort changeItemRepository,
            RoomOccupancy roomOccupancy
    ) {
        this.eventRepository = eventRepository;
        this.eventRequestRepository = eventRequestRepository;
        this.changeItemRepository = changeItemRepository;
        this.roomOccupancy = roomOccupancy;
    }

    @Transactional
    public EventRequestResponse execute(UUID submittedBy, SubmitEventRequest request) {
        Notification.create()
                .addErrorIf(
                        request.changes() == null || request.changes().isEmpty(),
                        "changes must contain at least one item")
                .raiseIfHasErrors();

        var eventRequest = EventRequest.open(UserId.of(submittedBy), request.justification());

        List<EventChangeItem> changeItems = new ArrayList<>();
        for (EventChangeRequest change : request.changes()) {
            changeItems.addAll(toChangeItems(eventRequest.getId(), changeItems.size(), change));
        }

        eventRequestRepository.save(eventRequest);
        changeItemRepository.saveAll(changeItems);

        return EventRequestMapper.toResponse(
                eventRequest, changeItems, EventRequestConflicts.preview(changeItems, roomOccupancy));
    }

    private List<EventChangeItem> toChangeItems(
            EventRequestId eventRequestId, int position, EventChangeRequest change) {
        return switch (change) {
            case CreateEventChange c -> createItems(eventRequestId, position, c);
            case UpdateEventChange u -> updateItems(eventRequestId, position, u);
            case CancelEventChange c -> cancelItems(eventRequestId, position, c);
            case ReactivateEventChange r -> reactivateItems(eventRequestId, position, r);
        };
    }

    private List<EventChangeItem> createItems(
            EventRequestId eventRequestId, int position, CreateEventChange change) {
        if (change.recurrenceRule() == null || change.recurrenceRule().isBlank()) {
            return List.of(EventChangeItem.create(eventRequestId, position,
                    snapshotOfCreation(change, change.startAt(), change.endAt(), null, null)));
        }

        RecurrenceRule rule = RecurrenceRule.parse(change.recurrenceRule());
        List<RecurrenceExpander.Occurrence> occurrences =
                RecurrenceExpander.expand(rule, change.startAt(), change.endAt());

        Notification.create()
                .addErrorIf(occurrences.isEmpty(),
                        "recurrenceRule produces no occurrence at or after startAt")
                .raiseIfHasErrors();

        SeriesId seriesId = new SeriesId();
        String canonicalRule = rule.format();

        List<EventChangeItem> items = new ArrayList<>();
        for (RecurrenceExpander.Occurrence occurrence : occurrences) {
            items.add(EventChangeItem.create(eventRequestId, position + items.size(),
                    snapshotOfCreation(
                            change, occurrence.startAt(), occurrence.endAt(), canonicalRule, seriesId)));
        }
        return items;
    }

    private List<EventChangeItem> updateItems(
            EventRequestId eventRequestId, int position, UpdateEventChange change) {
        Event reference = loadEvent(change.eventId());
        requireUnchangedRecurrenceRule(reference, change.recurrenceRule());

        SeriesTargets targets = targetsOf(reference, change.scope(), EventStatus.ACTIVE);

        if (targets.isSingleOccurrence()) {
            return List.of(EventChangeItem.update(eventRequestId, position, reference,
                    snapshotOfUpdate(change, change.startAt(), change.endAt(),
                            reference.getRecurrenceRule(), reference.getSeriesId())));
        }

        OccurrenceShift shift =
                OccurrenceShift.between(reference.getStartAt(), change.startAt(), change.endAt());
        String rule = ruleAfter(reference, targets, shift);

        List<EventChangeItem> items = new ArrayList<>();
        for (Event occurrence : targets.applicable()) {
            LocalDateTime startAt = shift.startFrom(occurrence.getStartAt());
            items.add(EventChangeItem.update(eventRequestId, position + items.size(), occurrence,
                    snapshotOfUpdate(change, startAt, startAt.plus(shift.duration()),
                            rule, occurrence.getSeriesId())));
        }
        return items;
    }

    private void requireUnchangedRecurrenceRule(Event event, String submitted) {
        if (submitted == null || submitted.isBlank()) return;
        if (!submitted.equals(event.getRecurrenceRule()))
            throw new InvalidStateException(
                    "recurrenceRule cannot be changed by an UPDATE. Cancel the remaining occurrences "
                            + "and create a new series instead");
    }

    private String ruleAfter(Event reference, SeriesTargets targets, OccurrenceShift shift) {
        String current = reference.getRecurrenceRule();
        if (current == null || !targets.coversWholeSeries()) return current;

        RecurrenceRule rule = RecurrenceRule.parse(current);
        if (rule.byDay().isEmpty()) return current;

        Set<DayOfWeek> days = targets.applicable().stream()
                .map(occurrence -> shift.startFrom(occurrence.getStartAt()).getDayOfWeek())
                .collect(Collectors.toSet());

        return rule.withByDay(days).format();
    }

    private List<EventChangeItem> cancelItems(
            EventRequestId eventRequestId, int position, CancelEventChange change) {
        List<Event> targets =
                targetsOf(loadEvent(change.eventId()), change.scope(), EventStatus.ACTIVE).applicable();

        List<EventChangeItem> items = new ArrayList<>();
        for (Event target : targets) {
            items.add(EventChangeItem.cancel(eventRequestId, position + items.size(), target));
        }
        return items;
    }

    private List<EventChangeItem> reactivateItems(
            EventRequestId eventRequestId, int position, ReactivateEventChange change) {
        List<Event> targets =
                targetsOf(loadEvent(change.eventId()), change.scope(), EventStatus.CANCELLED).applicable();

        List<EventChangeItem> items = new ArrayList<>();
        for (Event target : targets) {
            items.add(EventChangeItem.reactivate(eventRequestId, position + items.size(), target));
        }
        return items;
    }

    private SeriesTargets targetsOf(Event event, ChangeScope scope, EventStatus applicableTo) {
        ChangeScope effective = scope == null ? ChangeScope.THIS_OCCURRENCE : scope;
        if (effective == ChangeScope.THIS_OCCURRENCE) return SeriesTargets.single(event);

        if (event.getSeriesId() == null)
            throw new InvalidStateException(
                    "Scope " + effective + " requires an event that belongs to a recurring series");

        List<Event> series = eventRepository.findBySeriesId(event.getSeriesId());
        List<Event> applicable = series.stream()
                .filter(occurrence -> effective == ChangeScope.ALL_OCCURRENCES
                        || !occurrence.getStartAt().isBefore(event.getStartAt()))
                .filter(occurrence -> occurrence.getStatus() == applicableTo)
                .toList();

        if (applicable.isEmpty())
            throw new InvalidStateException(
                    "No occurrence in scope " + effective + " is in state " + applicableTo);

        return new SeriesTargets(effective, series, applicable);
    }

    private record SeriesTargets(ChangeScope scope, List<Event> series, List<Event> applicable) {
        static SeriesTargets single(Event event) {
            return new SeriesTargets(ChangeScope.THIS_OCCURRENCE, List.of(event), List.of(event));
        }

        boolean isSingleOccurrence() {
            return scope == ChangeScope.THIS_OCCURRENCE;
        }

        boolean coversWholeSeries() {
            return applicable.size() == series.size();
        }
    }

    private Event loadEvent(UUID eventId) {
        return eventRepository.findById(EventId.of(eventId))
                .orElseThrow(() -> new ResourceNotFoundException("Event", eventId));
    }

    private static EventSnapshot snapshotOfCreation(
            CreateEventChange change, LocalDateTime startAt, LocalDateTime endAt,
            String recurrenceRule, SeriesId seriesId
    ) {
        return EventSnapshot.of(
                RoomId.of(change.roomId()), change.title(), change.description(),
                startAt, endAt, change.isAllDay(), recurrenceRule, seriesId);
    }

    private static EventSnapshot snapshotOfUpdate(
            UpdateEventChange change, LocalDateTime startAt, LocalDateTime endAt,
            String recurrenceRule, SeriesId seriesId
    ) {
        return EventSnapshot.of(
                RoomId.of(change.roomId()), change.title(), change.description(),
                startAt, endAt, change.isAllDay(), recurrenceRule, seriesId);
    }
}
