package com.neoguara.rooms.event.domain.services;

import com.neoguara.rooms.event.domain.valueobjects.RecurrenceRule;
import com.neoguara.rooms.shared.domain.validation.Notification;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

public final class RecurrenceExpander {

    private RecurrenceExpander() {}

    public record Occurrence(LocalDateTime startAt, LocalDateTime endAt) {}

    public static List<Occurrence> expand(RecurrenceRule rule, LocalDateTime startAt, LocalDateTime endAt) {
        Notification.create()
                .addErrorIf(rule == null, "recurrence rule is required")
                .addErrorIf(startAt == null, "startAt is required")
                .addErrorIf(endAt == null, "endAt is required")
                .raiseIfHasErrors();

        Duration duration = Duration.between(startAt, endAt);
        List<LocalDateTime> starts = switch (rule.frequency()) {
            case DAILY -> everyNth(rule, startAt, Step.DAYS);
            case MONTHLY -> everyNth(rule, startAt, Step.MONTHS);
            case WEEKLY -> rule.byDay().isEmpty()
                    ? everyNth(rule, startAt, Step.WEEKS)
                    : weeklyByDay(rule, startAt);
        };

        return starts.stream().map(start -> new Occurrence(start, start.plus(duration))).toList();
    }

    private enum Step {
        DAYS, WEEKS, MONTHS;

        LocalDateTime from(LocalDateTime origin, int amount) {
            return switch (this) {
                case DAYS -> origin.plusDays(amount);
                case WEEKS -> origin.plusWeeks(amount);
                case MONTHS -> origin.plusMonths(amount);
            };
        }
    }

    private static List<LocalDateTime> everyNth(RecurrenceRule rule, LocalDateTime startAt, Step step) {
        List<LocalDateTime> starts = new ArrayList<>();
        for (int index = 0; starts.size() < limitOf(rule); index++) {
            LocalDateTime candidate = step.from(startAt, index * rule.interval());
            if (isAfterUntil(rule, candidate)) break;
            starts.add(candidate);
            raiseIfTooMany(starts);
        }
        return starts;
    }

    private static List<LocalDateTime> weeklyByDay(RecurrenceRule rule, LocalDateTime startAt) {
        List<LocalDateTime> starts = new ArrayList<>();
        LocalDate firstMonday = startAt.toLocalDate()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<DayOfWeek> days = rule.byDay().stream().sorted().toList();

        for (int week = 0; starts.size() < limitOf(rule); week++) {
            LocalDate weekStart = firstMonday.plusWeeks((long) week * rule.interval());
            if (rule.until() != null && weekStart.isAfter(rule.until())) break;

            for (DayOfWeek day : days) {
                LocalDateTime candidate = weekStart
                        .with(TemporalAdjusters.nextOrSame(day))
                        .atTime(startAt.toLocalTime());

                if (candidate.isBefore(startAt)) continue;
                if (isAfterUntil(rule, candidate)) break;

                starts.add(candidate);
                raiseIfTooMany(starts);
                if (starts.size() == limitOf(rule)) break;
            }
        }
        return starts;
    }

    private static int limitOf(RecurrenceRule rule) {
        return rule.count() != null ? rule.count() : Integer.MAX_VALUE;
    }

    private static boolean isAfterUntil(RecurrenceRule rule, LocalDateTime candidate) {
        return rule.until() != null && candidate.toLocalDate().isAfter(rule.until());
    }

    private static void raiseIfTooMany(List<LocalDateTime> starts) {
        if (starts.size() > RecurrenceRule.MAX_OCCURRENCES)
            Notification.create()
                    .addError("recurrence expands to more than " + RecurrenceRule.MAX_OCCURRENCES
                            + " occurrences, narrow UNTIL or use COUNT")
                    .raiseIfHasErrors();
    }
}
