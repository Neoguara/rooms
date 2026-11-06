package com.neoguara.rooms.event.domain.services;

import com.neoguara.rooms.event.domain.entities.Event;
import com.neoguara.rooms.event.domain.valueobjects.RoomId;

import java.time.LocalDateTime;
import java.util.List;

public final class LoadedOccupancy implements RoomOccupancy {

    private final List<Event> events;

    private LoadedOccupancy(List<Event> events) {
        this.events = List.copyOf(events);
    }

    public static RoomOccupancy of(List<Event> events) {
        return new LoadedOccupancy(events);
    }

    @Override
    public List<Event> occupying(RoomId roomId, LocalDateTime startAt, LocalDateTime endAt) {
        return events.stream()
                .filter(event -> event.getRoomId().equals(roomId))
                .filter(event -> event.getStartAt().isBefore(endAt) && event.getEndAt().isAfter(startAt))
                .toList();
    }
}
