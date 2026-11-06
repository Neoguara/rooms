package com.neoguara.rooms.shared.domain.exceptions;

import java.util.List;

public class ConflictException extends BusinessException {

    private final transient List<String> errors;

    public ConflictException(String message) {
        super(message);
        this.errors = List.of();
    }

    public ConflictException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
