package com.neoguara.rooms.event.infrastructure.repositories;

import com.neoguara.rooms.event.application.ports.PeriodRepositoryPort;
import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.event.domain.enums.PeriodStatus;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PeriodRepositoryImpl implements PeriodRepositoryPort {

    private final PeriodJpaRepository jpaRepository;

    public PeriodRepositoryImpl(PeriodJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Period save(Period period) {
        return jpaRepository.save(period);
    }

    @Override
    public Optional<Period> findById(PeriodId id) {
        return jpaRepository.findByIdAndStatusNot(id, PeriodStatus.DELETED);
    }

    @Override
    public List<Period> findAll() {
        return jpaRepository.findAllByStatusNotOrderByStartTime(PeriodStatus.DELETED);
    }
}
