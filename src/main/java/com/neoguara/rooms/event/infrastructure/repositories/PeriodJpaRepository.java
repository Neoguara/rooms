package com.neoguara.rooms.event.infrastructure.repositories;

import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.event.domain.enums.PeriodStatus;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeriodJpaRepository extends JpaRepository<Period, PeriodId> {
    List<Period> findAllByStatusNotOrderByStartTime(PeriodStatus status);
    Optional<Period> findByIdAndStatusNot(PeriodId id, PeriodStatus status);
}
