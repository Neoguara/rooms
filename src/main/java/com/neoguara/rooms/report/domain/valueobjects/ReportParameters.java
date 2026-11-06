package com.neoguara.rooms.report.domain.valueobjects;

import jakarta.persistence.Embeddable;

import java.time.LocalDateTime;
import java.util.UUID;

@Embeddable
public record ReportParameters(LocalDateTime startAt, LocalDateTime endAt, UUID roomId) {

    public static ReportParameters of(LocalDateTime startAt, LocalDateTime endAt, UUID roomId) {
        return new ReportParameters(startAt, endAt, roomId);
    }

    public boolean isRoomScoped() {
        return roomId != null;
    }
}
