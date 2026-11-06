package com.neoguara.rooms.report.infrastructure.listeners;

import com.neoguara.rooms.report.application.usecases.ReconcileOrphanedReportsUseCase;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class OrphanedReportListener {

    private final ReconcileOrphanedReportsUseCase reconcileOrphanedReportsUseCase;

    private final LocalDateTime bootedAt = LocalDateTime.now();

    OrphanedReportListener(ReconcileOrphanedReportsUseCase reconcileOrphanedReportsUseCase) {
        this.reconcileOrphanedReportsUseCase = reconcileOrphanedReportsUseCase;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void failReportsInterruptedByShutdown() {
        reconcileOrphanedReportsUseCase.execute(bootedAt);
    }
}
