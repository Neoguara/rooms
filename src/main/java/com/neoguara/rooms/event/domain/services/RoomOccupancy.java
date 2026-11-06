package com.neoguara.rooms.event.domain.services;

import com.neoguara.rooms.event.domain.entities.Event;
import com.neoguara.rooms.event.domain.valueobjects.RoomId;

import java.time.LocalDateTime;
import java.util.List;

@FunctionalInterface
public interface RoomOccupancy {

    List<Event> occupying(RoomId roomId, LocalDateTime startAt, LocalDateTime endAt);
}
