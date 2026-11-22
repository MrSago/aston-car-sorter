package com.aston.carsorter.domain.user;

import com.aston.sorter.exceptions.ValidationException;

public record PasswordHash(String value) {
    public PasswordHash {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("password", "Хеш пароля не может быть пустым");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[***]";
    }
}
