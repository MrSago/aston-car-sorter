package com.aston.carsorter.exception;

import java.util.Objects;

public class ValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String field;
    private final transient Object rejectedValue;

    public ValidationException(String message) {
        this(message, null, null);
    }

    public ValidationException(String message, String field, Object rejectedValue) {
        super(buildMessage(message, field, rejectedValue));
        this.field = field;
        this.rejectedValue = rejectedValue;
    }

    public String getField() {
        return field;
    }

    public Object getRejectedValue() {
        return rejectedValue;
    }

    public boolean hasField() {
        return field != null;
    }

    private static String buildMessage(String message, String field, Object rejectedValue) {
        Objects.requireNonNull(message, "message не может быть null");

        StringBuilder sb = new StringBuilder(message);
        if (field != null) {
            sb.append(" [поле: ").append(field).append("]");
        }
        if (rejectedValue != null) {
            sb.append(" [значение: ").append(rejectedValue).append("]");
        }
        return sb.toString();
    }
}