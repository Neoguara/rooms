package com.neoguara.rooms.report.application.usecases;

import com.neoguara.rooms.report.application.dtos.ReportResponse;
import com.neoguara.rooms.report.application.mappers.ReportMapper;
import com.neoguara.rooms.report.application.ports.ReportRepositoryPort;
import com.neoguara.rooms.report.domain.entities.Report;
import com.neoguara.rooms.report.domain.valueobjects.ReportId;
import com.neoguara.rooms.report.domain.valueobjects.UserId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GetReportUseCase {

    private final ReportRepositoryPort repository;

    GetReportUseCase(ReportRepositoryPort repository) {
        this.repository = repository;
    }

    public List<ReportResponse> findAll() {
        return repository.findAll().stream().map(ReportMapper::toResponse).toList();
    }

    public ReportResponse execute(UUID reportId, UUID requesterId) {
        Report report = repository.findById(ReportId.of(reportId))
                .orElseThrow(() -> new ResourceNotFoundException("Report", reportId));

        if (!report.isOwnedBy(UserId.of(requesterId)))
            throw new ResourceNotFoundException("Report", reportId);

        return ReportMapper.toResponse(report);
    }
}
