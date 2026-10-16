package com.neoguara.rooms.event.application.mappers;

import com.neoguara.rooms.event.application.dtos.period.CreatePeriodRequest;
import com.neoguara.rooms.event.application.dtos.period.PeriodResponse;
import com.neoguara.rooms.event.domain.entities.Period;

public class PeriodMapper {

    private PeriodMapper() {}

    public static Period toDomain(CreatePeriodRequest request) {
        return Period.create(
                request.name(),
                request.description(),
                request.startTime(),
                request.endTime(),
                request.color()
        );
    }

    public static PeriodResponse toResponse(Period period) {
        return new PeriodResponse(
                period.getId().id(),
                period.getName(),
                period.getDescription(),
                period.getStartTime(),
                period.getEndTime(),
                period.getColor(),
                period.getStatus(),
                period.getCreatedAt(),
                period.getUpdatedAt()
        );
    }
}
