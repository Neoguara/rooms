package com.neoguara.rooms.event.application.usecases.period;

import com.neoguara.rooms.event.application.dtos.period.PeriodResponse;
import com.neoguara.rooms.event.application.dtos.period.UpdatePeriodRequest;
import com.neoguara.rooms.event.application.mappers.PeriodMapper;
import com.neoguara.rooms.event.application.ports.PeriodRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdatePeriodUseCase {

    private final PeriodRepositoryPort repository;

    public UpdatePeriodUseCase(PeriodRepositoryPort repository) {
        this.repository = repository;
    }

    public PeriodResponse execute(UUID id, UpdatePeriodRequest request) {
        Period period = repository.findById(PeriodId.of(id))
                .orElseThrow(() -> new ResourceNotFoundException("Period", id));

        period.update(
                request.name(),
                request.description(),
                request.startTime(),
                request.endTime(),
                request.color()
        );

        return PeriodMapper.toResponse(repository.save(period));
    }
}
