package com.aston.carsorter.domain.user;


import java.util.regex.Pattern;

import com.aston.sorter.exceptions.ValidationException;

public record Email(String value) {
    public static final int MAX_LENGTH = 254;
    private static final Pattern PATTERN = Pattern.compile("[^@\\s;]+@[^@\\s;.]+(\\.[^@\\s;.]+)+");

    public Email {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException("email", "Почта не может быть пустой");
        }
        if (value.length() > MAX_LENGTH || !PATTERN.matcher(value).matches()) {
            throw new ValidationException("email", String.format("Некорректная почта: \"%s\"", value));
        }
    }
}