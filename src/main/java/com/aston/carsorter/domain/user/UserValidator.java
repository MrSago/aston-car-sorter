package com.aston.carsorter.domain.user;

import com.aston.carsorter.domain.ValidationException;

public final class UserValidator {

    public static final int MAX_NAME_LENGTH = 100;

    private UserValidator() {}

    public static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("name", "имя не может быть пустым");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("name", "имя длиннее " + MAX_NAME_LENGTH + " символов");
        }
    }
}
