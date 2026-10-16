package com.neoguara.rooms.event.application.usecases.period;

import com.neoguara.rooms.event.application.dtos.period.PeriodResponse;
import com.neoguara.rooms.event.application.dtos.period.UpdatePeriodStatusRequest;
import com.neoguara.rooms.event.application.mappers.PeriodMapper;
import com.neoguara.rooms.event.application.ports.PeriodRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdatePeriodStatusUseCase {

    private final PeriodRepositoryPort repository;

    public UpdatePeriodStatusUseCase(PeriodRepositoryPort repository) {
        this.repository = repository;
    }

    public PeriodResponse execute(UUID id, UpdatePeriodStatusRequest.Status status) {
        Period period = repository.findById(PeriodId.of(id))
                .orElseThrow(() -> new ResourceNotFoundException("Period", id));

        switch (status) {
            case ACTIVE -> period.activate();
            case INACTIVE -> period.deactivate();
        }

        return PeriodMapper.toResponse(repository.save(period));
    }
}
