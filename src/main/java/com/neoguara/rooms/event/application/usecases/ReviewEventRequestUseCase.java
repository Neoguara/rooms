package com.neoguara.rooms.event.application.usecases;

import com.neoguara.rooms.event.application.dtos.EventRequestResponse;
import com.neoguara.rooms.event.application.dtos.ReviewEventRequest;
import com.neoguara.rooms.event.application.mappers.EventRequestMapper;
import com.neoguara.rooms.event.application.ports.ApprovalRepositoryPort;
import com.neoguara.rooms.event.application.ports.EventChangeItemRepositoryPort;
import com.neoguara.rooms.event.application.ports.EventRepositoryPort;
import com.neoguara.rooms.event.application.ports.EventRequestRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Approval;
import com.neoguara.rooms.event.domain.entities.Event;
import com.neoguara.rooms.event.domain.entities.EventChangeItem;
import com.neoguara.rooms.event.domain.enums.EventChangeType;
import com.neoguara.rooms.event.domain.services.RoomOccupancy;
import com.neoguara.rooms.event.domain.valueobjects.EventId;
import com.neoguara.rooms.event.domain.valueobjects.EventRequestId;
import com.neoguara.rooms.event.domain.valueobjects.EventSnapshot;
import com.neoguara.rooms.event.domain.valueobjects.UserId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import com.neoguara.rooms.shared.domain.validation.Notification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ReviewEventRequestUseCase {

    private final EventRepositoryPort eventRepository;
    private final EventRequestRepositoryPort eventRequestRepository;
    private final EventChangeItemRepositoryPort changeItemRepository;
    private final ApprovalRepositoryPort approvalRepository;
    private final RoomOccupancy roomOccupancy;

    public ReviewEventRequestUseCase(
            EventRepositoryPort eventRepository,
            EventRequestRepositoryPort eventRequestRepository,
            EventChangeItemRepositoryPort changeItemRepository,
            ApprovalRepositoryPort approvalRepository,
            RoomOccupancy roomOccupancy
    ) {
        this.eventRepository = eventRepository;
        this.eventRequestRepository = eventRequestRepository;
        this.changeItemRepository = changeItemRepository;
        this.approvalRepository = approvalRepository;
        this.roomOccupancy = roomOccupancy;
    }

    @Transactional
    public EventRequestResponse execute(UUID eventRequestId, UUID reviewedBy, ReviewEventRequest review) {
        var requestId = EventRequestId.of(eventRequestId);

        var eventRequest = eventRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Event request", eventRequestId));

        Notification.create()
                .addErrorIf(review.decision() == null, "decision is required")
                .raiseIfHasErrors();

        var changeItems = changeItemRepository.findByEventRequestId(requestId);

        switch (review.decision()) {
            case APPROVED -> {
                eventRequest.approve();
                for (EventChangeItem item : changeItems) {
                    apply(item);
                }
                changeItemRepository.saveAll(changeItems);
            }
            case REJECTED -> eventRequest.reject();
        }

        eventRequestRepository.save(eventRequest);
        approvalRepository.save(
                Approval.of(requestId, UserId.of(reviewedBy), review.decision(), review.comment()));

        return EventRequestMapper.toResponse(eventRequest, changeItems);
    }

    private void apply(EventChangeItem item) {
        EventSnapshot after = item.getAfter();

        if (item.getType() == EventChangeType.CREATE) {
            Event created = Event.create(
                    after.getRoomId(),
                    after.getTitle(),
                    after.getDescription(),
                    after.getStartAt(),
                    after.getEndAt(),
                    after.isAllDay(),
                    after.getRecurrenceRule(),
                    after.getSeriesId(),
                    roomOccupancy
            );
            eventRepository.save(created);
            item.linkCreatedEvent(created.getId());
            return;
        }

        Event event = eventRepository.findById(item.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", item.getEventId().id()));

        switch (item.getType()) {
            case UPDATE -> event.update(
                    after.getRoomId(),
                    after.getTitle(),
                    after.getDescription(),
                    after.getStartAt(),
                    after.getEndAt(),
                    after.isAllDay(),
                    after.getRecurrenceRule(),
                    roomOccupancy
            );
            case CANCEL -> event.cancel();
            case REACTIVATE -> event.reactivate(roomOccupancy);
            case DISCARD -> event.discard();
            case CREATE -> throw new IllegalStateException("CREATE is handled before this point");
        }
        eventRepository.save(event);
    }
}
