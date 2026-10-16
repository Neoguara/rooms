package com.neoguara.rooms.event.application.ports;

import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.event.domain.valueobjects.PeriodId;

import java.util.List;
import java.util.Optional;

public interface PeriodRepositoryPort {
    Period save(Period period);
    Optional<Period> findById(PeriodId id);

    /**
     * Já ordenado por hora de início: é a ordem em que a interface mostra os períodos do dia.
     */
    List<Period> findAll();
}
