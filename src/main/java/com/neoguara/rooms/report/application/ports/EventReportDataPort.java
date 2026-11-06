package com.neoguara.rooms.report.application.ports;

import com.neoguara.rooms.report.application.dtos.EventReportRow;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface EventReportDataPort {

    List<EventReportRow> findForReport(LocalDateTime startAt, LocalDateTime endAt);

    List<EventReportRow> findForReportByRoom(UUID roomId, LocalDateTime startAt, LocalDateTime endAt);
}
