package com.neoguara.rooms.event.domain.enums;

import java.util.EnumSet;
import java.util.Set;

public enum EventStatus {
    ACTIVE,
    CANCELLED,
    COMPLETED,
    ARCHIVED,
    DISCARDED;

    private static final Set<EventStatus> OCCUPYING = EnumSet.of(ACTIVE, COMPLETED);

    public boolean occupiesRoom() {
        return OCCUPYING.contains(this);
    }

    public static Set<EventStatus> occupying() {
        return OCCUPYING;
    }
}
