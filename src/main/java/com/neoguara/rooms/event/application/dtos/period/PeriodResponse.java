package com.neoguara.rooms.event.application.dtos.period;

import com.neoguara.rooms.event.domain.enums.PeriodStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Schema(description = "Dados de um período. Todos os campos são sempre retornados.")
public record PeriodResponse(
        @Schema(description = "ID do período", requiredMode = Schema.RequiredMode.REQUIRED)
        UUID id,

        @Schema(description = "Nome do período", requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "Descrição do período", requiredMode = Schema.RequiredMode.REQUIRED)
        String description,

        @Schema(description = "Hora de início", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalTime startTime,

        @Schema(description = "Hora de fim", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalTime endTime,

        @Schema(description = "Cor do período em hexadecimal", requiredMode = Schema.RequiredMode.REQUIRED)
        String color,

        @Schema(description = "Status atual do período", requiredMode = Schema.RequiredMode.REQUIRED)
        PeriodStatus status,

        @Schema(description = "Data de criação", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime createdAt,

        @Schema(description = "Data da última atualização", requiredMode = Schema.RequiredMode.REQUIRED)
        LocalDateTime updatedAt
) {}
