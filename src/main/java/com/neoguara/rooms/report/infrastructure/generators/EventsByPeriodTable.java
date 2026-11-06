package com.neoguara.rooms.report.infrastructure.generators;

import com.neoguara.rooms.report.application.dtos.EventReportRow;
import com.neoguara.rooms.report.application.ports.EventReportDataPort;
import com.neoguara.rooms.report.application.ports.RoomReportDataPort;
import com.neoguara.rooms.report.domain.valueobjects.ReportParameters;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class EventsByPeriodTable {

    static final List<String> HEADERS =
            List.of("Título", "Sala", "Início", "Fim", "Dia inteiro", "Status", "Série");

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private EventsByPeriodTable() {}

    static List<List<String>> rows(
            EventReportDataPort eventData,
            RoomReportDataPort roomData,
            ReportParameters parameters
    ) {
        List<EventReportRow> rows = parameters.isRoomScoped()
                ? eventData.findForReportByRoom(parameters.roomId(), parameters.startAt(), parameters.endAt())
                : eventData.findForReport(parameters.startAt(), parameters.endAt());

        Map<UUID, String> roomLabels = roomData.resolveRoomLabels(
                rows.stream().map(EventReportRow::roomId).distinct().toList());

        return rows.stream().map(row -> toLine(row, roomLabels)).toList();
    }

    private static List<String> toLine(EventReportRow row, Map<UUID, String> roomLabels) {
        return List.of(
                text(row.title()),
                roomLabels.getOrDefault(row.roomId(), String.valueOf(row.roomId())),
                timestamp(row.startAt()),
                timestamp(row.endAt()),
                Boolean.TRUE.equals(row.allDay()) ? "Sim" : "Não",
                text(row.status()),
                row.seriesId() != null ? row.seriesId().toString() : ""
        );
    }

    private static String timestamp(LocalDateTime value) {
        return value != null ? TIMESTAMP.format(value) : "";
    }

    private static String text(String value) {
        return value != null ? value : "";
    }
}
