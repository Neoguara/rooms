package com.neoguara.rooms.event.domain.services;

import com.neoguara.rooms.event.domain.entities.Event;
import com.neoguara.rooms.event.domain.valueobjects.RoomId;

import java.time.LocalDateTime;
import java.util.UUID;

public record OccupiedSlot(
        UUID id,
        RoomId roomId,
        String title,
        LocalDateTime startAt,
        LocalDateTime endAt
) {
    public static OccupiedSlot of(Event event) {
        return new OccupiedSlot(
                event.getId().id(), event.getRoomId(), event.getTitle(),
                event.getStartAt(), event.getEndAt());
    }

    public boolean competesWith(OccupiedSlot other) {
        return !id.equals(other.id)
                && roomId.equals(other.roomId)
                && startAt.isBefore(other.endAt)
                && endAt.isAfter(other.startAt);
    }
}
