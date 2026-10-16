package com.neoguara.rooms.event.application.usecases.period;

import com.neoguara.rooms.event.application.ports.PeriodRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class DeletePeriodUseCase {

    private final PeriodRepositoryPort repository;

    public DeletePeriodUseCase(PeriodRepositoryPort repository) {
        this.repository = repository;
    }

    public void execute(UUID id) {
        Period period = repository.findById(PeriodId.of(id))
                .orElseThrow(() -> new ResourceNotFoundException("Period", id));
        period.delete();
        repository.save(period);
    }
}
