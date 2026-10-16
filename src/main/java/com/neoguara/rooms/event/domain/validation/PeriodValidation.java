package com.neoguara.rooms.event.domain.validation;

import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.shared.domain.validation.Notification;
import com.neoguara.rooms.shared.domain.validation.Validator;

import java.util.regex.Pattern;

public class PeriodValidation implements Validator<Period> {

    /**
     * A cor vai para o seletor da interface, que a aplica direto no estilo do elemento. Nome de cor
     * ("azul") obrigaria o consumidor da API a manter uma tabela de tradução própria.
     */
    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    @Override
    public void validate(Period target, Notification notification) {
        notification
                .addErrorIf(target.getName() == null || target.getName().isBlank(), "name is required")
                .addErrorIf(target.getDescription() == null || target.getDescription().isBlank(), "description is required")
                .addErrorIf(target.getStartTime() == null, "startTime is required")
                .addErrorIf(target.getEndTime() == null, "endTime is required")
                .addErrorIf(target.getColor() == null || target.getColor().isBlank(), "color is required");

        if (target.getColor() != null && !target.getColor().isBlank() && !HEX_COLOR.matcher(target.getColor()).matches()) {
            notification.addError("color must be a hex value like #1E88E5");
        }

        // Horários iguais também são recusados: período de duração zero não seleciona nada. Como
        // fim precisa vir depois do início, um turno que cruza a meia-noite se modela como dois
        // períodos.
        if (target.getStartTime() != null && target.getEndTime() != null
                && !target.getEndTime().isAfter(target.getStartTime())) {
            notification.addError("endTime must be after startTime");
        }
    }
}
