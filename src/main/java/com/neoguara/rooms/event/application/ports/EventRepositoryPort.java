package com.neoguara.rooms.event.application.ports;

import com.neoguara.rooms.event.domain.entities.Event;
import com.neoguara.rooms.event.domain.valueobjects.EventId;
import com.neoguara.rooms.event.domain.valueobjects.RoomId;
import com.neoguara.rooms.event.domain.valueobjects.SeriesId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventRepositoryPort {
    List<Event> findAll();
    Optional<Event> findById(EventId id);
    Event save(Event event);
    List<UUID> findOccupiedRoomIds(LocalDateTime startAt, LocalDateTime endAt);

    List<Event> findOverlapping(RoomId roomId, LocalDateTime startAt, LocalDateTime endAt);

    List<Event> findOccupyingBetween(LocalDateTime from, LocalDateTime to);

    List<Event> findBySeriesId(SeriesId seriesId);

    List<Event> findExistingBetween(LocalDateTime from, LocalDateTime to);

    List<Event> findExistingBetweenByRoom(RoomId roomId, LocalDateTime from, LocalDateTime to);
}
