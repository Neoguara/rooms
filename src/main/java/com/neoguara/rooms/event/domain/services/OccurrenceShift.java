package com.neoguara.rooms.event.domain.services;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public record OccurrenceShift(long days, LocalTime timeOfDay, Duration duration) {

    public static OccurrenceShift between(
            LocalDateTime referenceStart, LocalDateTime newStart, LocalDateTime newEnd) {
        return new OccurrenceShift(
                ChronoUnit.DAYS.between(referenceStart.toLocalDate(), newStart.toLocalDate()),
                newStart.toLocalTime(),
                Duration.between(newStart, newEnd));
    }

    public LocalDateTime startFrom(LocalDateTime occurrenceStart) {
        return occurrenceStart.toLocalDate().plusDays(days).atTime(timeOfDay);
    }

    public LocalDateTime endFrom(LocalDateTime occurrenceStart) {
        return startFrom(occurrenceStart).plus(duration);
    }
}
