package com.neoguara.rooms.report.application.usecases;

import com.neoguara.rooms.report.application.dtos.ReportResponse;
import com.neoguara.rooms.report.application.dtos.SubmitReportRequest;
import com.neoguara.rooms.report.application.events.ReportRequested;
import com.neoguara.rooms.report.application.mappers.ReportMapper;
import com.neoguara.rooms.report.application.ports.ReportRepositoryPort;
import com.neoguara.rooms.report.application.services.ReportGeneratorRegistry;
import com.neoguara.rooms.report.domain.entities.Report;
import com.neoguara.rooms.report.domain.valueobjects.ReportParameters;
import com.neoguara.rooms.report.domain.valueobjects.UserId;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SubmitReportUseCase {

    private final ReportRepositoryPort repository;
    private final ReportGeneratorRegistry generators;
    private final ApplicationEventPublisher publisher;

    SubmitReportUseCase(
            ReportRepositoryPort repository,
            ReportGeneratorRegistry generators,
            ApplicationEventPublisher publisher
    ) {
        this.repository = repository;
        this.generators = generators;
        this.publisher = publisher;
    }

    @Transactional
        public ReportResponse execute(UUID requestedBy, SubmitReportRequest request) {
        Report report = Report.request(
                UserId.of(requestedBy),
                request.type(),
                request.format(),
                ReportParameters.of(request.startAt(), request.endAt(), request.roomId())
        );

        generators.require(report.getType(), report.getFormat());

        Report saved = repository.save(report);

        publisher.publishEvent(new ReportRequested(saved.getId().id()));

        return ReportMapper.toResponse(saved);
    }
}
