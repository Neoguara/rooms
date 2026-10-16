package com.neoguara.rooms.event.application.dtos.period;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Novo status do período")
public record UpdatePeriodStatusRequest(
        @Schema(description = "Status desejado: ACTIVE ativa um período INACTIVE, "
                + "INACTIVE o esconde do seletor de horários (obrigatório antes de deletar)",
                requiredMode = Schema.RequiredMode.REQUIRED)
        Status status
) {
    public enum Status { ACTIVE, INACTIVE }
}
