package com.aston.carsorter.domain.user;

import java.util.Comparator;

public record User(String name, Email email, PasswordHash password) implements Comparable<User> {
    
    private static final Comparator<User> NATURAL_ORDER = Comparator
            .comparing(User::name)
            .thenComparing(u -> u.email().value())
            .thenComparing(u -> u.password().value());

    public User {
        UserValidator.validateName(name);
        if (email == null) {
            throw new com.aston.carsorter.domain.ValidationException("email", "Почта обязательна");
        }
        if (password == null) {
            throw new com.aston.carsorter.domain.ValidationException("password", "Пароль обязателен");
        }
    }

    @Override
    public int compareTo(User other) {
        return NATURAL_ORDER.compare(this, other);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String name;
        private Email email;
        private PasswordHash password;

        private Builder() { }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = new Email(email);
            return this;
        }

        public Builder password(PasswordHash password) {
            this.password = password;
            return this;
        }

        public User build() {
            return new User(name, email, password);
        }
    }
}
