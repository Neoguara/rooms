package com.neoguara.rooms.report.application.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record EventReportRow(
        UUID eventId,
        UUID roomId,
        String title,
        LocalDateTime startAt,
        LocalDateTime endAt,
        Boolean allDay,
        String status,
        UUID seriesId
) {}
