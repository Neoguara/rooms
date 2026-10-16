package com.neoguara.rooms.event.application.usecases.period;

import com.neoguara.rooms.event.application.dtos.period.CreatePeriodRequest;
import com.neoguara.rooms.event.application.dtos.period.PeriodResponse;
import com.neoguara.rooms.event.application.mappers.PeriodMapper;
import com.neoguara.rooms.event.application.ports.PeriodRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Period;
import org.springframework.stereotype.Service;

@Service
public class CreatePeriodUseCase {

    private final PeriodRepositoryPort repository;

    public CreatePeriodUseCase(PeriodRepositoryPort repository) {
        this.repository = repository;
    }

    public PeriodResponse execute(CreatePeriodRequest request) {
        Period period = PeriodMapper.toDomain(request);
        Period saved = repository.save(period);
        return PeriodMapper.toResponse(saved);
    }
}
