package com.neoguara.rooms.event.application.usecases.period;

import com.neoguara.rooms.event.application.dtos.period.PeriodResponse;
import com.neoguara.rooms.event.application.mappers.PeriodMapper;
import com.neoguara.rooms.event.application.ports.PeriodRepositoryPort;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import com.neoguara.rooms.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class GetPeriodUseCase {

    private final PeriodRepositoryPort repository;

    public GetPeriodUseCase(PeriodRepositoryPort repository) {
        this.repository = repository;
    }

    public PeriodResponse findById(UUID id) {
        return repository.findById(PeriodId.of(id))
                .map(PeriodMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Period", id));
    }

    public List<PeriodResponse> findAll() {
        return repository.findAll().stream()
                .map(PeriodMapper::toResponse)
                .toList();
    }
}
