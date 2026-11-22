package com.aston.carsorter.domain.user;

public record PasswordHash(String value) {

    public PasswordHash {
        if (value == null || value.isBlank()) {
            throw new ValidationException("password", "Хеш пароля не может быть пустым");
        }
    }

    @Override
    public String toString() {
        return "PasswordHash[***]";
    }
}
