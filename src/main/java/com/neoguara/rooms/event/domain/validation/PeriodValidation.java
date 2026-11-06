package com.neoguara.rooms.event.domain.validation;

import com.neoguara.rooms.event.domain.entities.Period;
import com.neoguara.rooms.shared.domain.validation.Notification;
import com.neoguara.rooms.shared.domain.validation.Validator;

import java.util.regex.Pattern;

public class PeriodValidation implements Validator<Period> {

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

        if (target.getStartTime() != null && target.getEndTime() != null
                && !target.getEndTime().isAfter(target.getStartTime())) {
            notification.addError("endTime must be after startTime");
        }
    }
}
