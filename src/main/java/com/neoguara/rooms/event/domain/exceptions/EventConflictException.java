package com.neoguara.rooms.event.domain.exceptions;

import com.neoguara.rooms.event.domain.services.EventConflict;
import com.neoguara.rooms.shared.domain.exceptions.ConflictException;

import java.util.List;

public class EventConflictException extends ConflictException {

    private final transient List<EventConflict> conflicts;

    public EventConflictException(List<EventConflict> conflicts) {
        super(conflicts.stream().map(EventConflict::describe).toList());
        this.conflicts = List.copyOf(conflicts);
    }

    public List<EventConflict> getConflicts() {
        return conflicts;
    }
}
