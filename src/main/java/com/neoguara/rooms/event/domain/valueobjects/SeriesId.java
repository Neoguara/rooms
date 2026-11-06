package com.neoguara.rooms.event.domain.valueobjects;

import com.neoguara.rooms.shared.domain.exceptions.DomainValidationException;
import com.neoguara.rooms.shared.domain.validation.Notification;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public record SeriesId(UUID id) {
    public SeriesId {
        if (id == null) throw new DomainValidationException(Notification.create().addError("SeriesId must not be null"));
    }

    public SeriesId() {
        this(UUID.randomUUID());
    }

    public static SeriesId of(UUID id) {
        return new SeriesId(id);
    }
}
