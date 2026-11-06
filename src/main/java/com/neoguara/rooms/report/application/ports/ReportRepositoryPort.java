package com.neoguara.rooms.report.application.ports;

import com.neoguara.rooms.report.domain.entities.Report;
import com.neoguara.rooms.report.domain.enums.ReportStatus;
import com.neoguara.rooms.report.domain.valueobjects.ReportId;

import java.util.List;
import java.util.Optional;

public interface ReportRepositoryPort {
    Report save(Report report);
    Optional<Report> findById(ReportId id);

    List<Report> findAll();

    List<Report> findByStatus(ReportStatus status);
}
