package com.neoguara.rooms.event.domain.valueobjects;

import com.neoguara.rooms.shared.domain.exceptions.DomainValidationException;
import com.neoguara.rooms.shared.domain.validation.Notification;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public record PeriodId(UUID id) {
    public PeriodId {
        if (id == null) throw new DomainValidationException(Notification.create().addError("PeriodId must not be null"));
    }

    public PeriodId() {
        this(UUID.randomUUID());
    }

    public static PeriodId of(UUID id) {
        return new PeriodId(id);
    }

}
