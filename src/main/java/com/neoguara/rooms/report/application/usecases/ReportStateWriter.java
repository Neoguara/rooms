package com.neoguara.rooms.report.application.usecases;

import com.neoguara.rooms.report.application.ports.ReportRepositoryPort;
import com.neoguara.rooms.report.domain.entities.Report;
import com.neoguara.rooms.report.domain.valueobjects.ReportArtifact;
import com.neoguara.rooms.report.domain.valueobjects.ReportId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportStateWriter {

    private final ReportRepositoryPort repository;

    ReportStateWriter(ReportRepositoryPort repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Report markProcessing(ReportId id) {
        Report report = load(id);
        report.start();
        return repository.save(report);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markCompleted(ReportId id, ReportArtifact artifact) {
        Report report = load(id);
        report.complete(artifact);
        repository.save(report);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(ReportId id, String reason) {
        Report report = load(id);
        report.fail(reason);
        repository.save(report);
    }

    private Report load(ReportId id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report", id.id()));
    }
}
