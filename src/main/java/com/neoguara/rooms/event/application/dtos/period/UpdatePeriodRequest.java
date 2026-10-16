package com.neoguara.rooms.event.application.dtos.period;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalTime;

@Schema(description = """
        Dados para atualização de um período. A atualização substitui todos os campos, \
        portanto todos são obrigatórios: campos omitidos são interpretados como nulos e resultam em 422.""")
public record UpdatePeriodRequest(
        @Schema(description = "Nome do período", example = "Primeiro período",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "Descrição do período", example = "Primeira aula do dia",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String description,

        @Schema(description = "Hora de início, no formato HH:mm:ss", example = "08:10:00",
                requiredMode = Schema.RequiredMode.REQUIRED)
        LocalTime startTime,

        @Schema(description = """
                Hora de fim, no formato HH:mm:ss. Precisa ser posterior à hora de início: \
                um turno que cruza a meia-noite se cadastra como dois períodos.""",
                example = "10:20:00",
                requiredMode = Schema.RequiredMode.REQUIRED)
        LocalTime endTime,

        @Schema(description = "Cor do período em hexadecimal, usada pela interface no seletor de horários",
                example = "#1E88E5",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String color
) {}
