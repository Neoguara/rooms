package com.neoguara.rooms.report.application.usecases;

import com.neoguara.rooms.report.application.ports.ReportRepositoryPort;
import com.neoguara.rooms.report.domain.entities.Report;
import com.neoguara.rooms.report.domain.enums.ReportStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReconcileOrphanedReportsUseCase {

    private static final String REASON = "Interrupted by application shutdown";

    private final ReportRepositoryPort repository;

    ReconcileOrphanedReportsUseCase(ReportRepositoryPort repository) {
        this.repository = repository;
    }

    @Transactional
    public int execute(LocalDateTime bootedAt) {
        List<Report> orphaned = repository.findByStatus(ReportStatus.PROCESSING).stream()
                .filter(report -> report.getStartedAt() != null)
                .filter(report -> report.getStartedAt().isBefore(bootedAt))
                .toList();

        orphaned.forEach(report -> {
            report.fail(REASON);
            repository.save(report);
        });

        return orphaned.size();
    }
}
