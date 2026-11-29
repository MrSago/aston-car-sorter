package com.aston.carsorter.security;

import com.aston.carsorter.domain.user.PasswordHash;
import com.aston.carsorter.domain.user.PasswordHasher;
import java.util.Objects;

public final class Rot13PasswordHasher implements PasswordHasher {

    private static final int SHIFT = 13;
    private static final int ALPHABET_SIZE = 26;

    @Override
    public PasswordHash hash(String raw) {
        Objects.requireNonNull(raw, "raw");
        StringBuilder rotated = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            rotated.append(rotate(raw.charAt(i)));
        }
        return new PasswordHash(rotated.toString());
    }

    private static char rotate(char symbol) {
        if (symbol >= 'a' && symbol <= 'z') {
            return shift(symbol, 'a');
        }
        if (symbol >= 'A' && symbol <= 'Z') {
            return shift(symbol, 'A');
        }
        return symbol;
    }

    private static char shift(char symbol, char first) {
        return (char) (first + (symbol - first + SHIFT) % ALPHABET_SIZE);
    }
}
