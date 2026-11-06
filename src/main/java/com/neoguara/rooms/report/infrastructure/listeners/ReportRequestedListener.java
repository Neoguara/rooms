package com.neoguara.rooms.report.infrastructure.listeners;

import com.neoguara.rooms.report.application.events.ReportRequested;
import com.neoguara.rooms.report.application.usecases.GenerateReportUseCase;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
public class ReportRequestedListener {

    private final GenerateReportUseCase generateReportUseCase;

    ReportRequestedListener(GenerateReportUseCase generateReportUseCase) {
        this.generateReportUseCase = generateReportUseCase;
    }

    @ApplicationModuleListener
    public void on(ReportRequested event) {
        generateReportUseCase.execute(event.reportId());
    }
}
