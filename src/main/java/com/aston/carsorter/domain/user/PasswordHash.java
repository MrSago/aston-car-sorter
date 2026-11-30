package com.aston.carsorter.domain.user;

import com.aston.carsorter.domain.ValidationException;

public record PasswordHash(String value) {

    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new ValidationException("password", "хеш пароля не может быть пустым");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[***]";
    }
}
