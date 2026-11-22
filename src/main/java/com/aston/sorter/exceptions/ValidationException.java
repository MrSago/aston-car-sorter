package com.aston.sorter.exceptions;

import java.util.Objects;

public final class ValidationException extends RuntimeException {
    private final String field;

    public ValidationException(String field, String message) {
        super(Objects.requireNonNull(message, "Сообщение не может быть null"));
        this.field = Objects.requireNonNull(field, "Имя поля не может быть null");
    }

    public String field() {
        return field;
    }
}
