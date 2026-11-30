package com.aston.carsorter.infrastructure.user;

import com.aston.carsorter.domain.ValidationException;
import com.aston.carsorter.domain.user.PasswordHasher;
import com.aston.carsorter.domain.user.User;
import com.aston.carsorter.domain.user.UserValidator;
import com.aston.carsorter.infrastructure.io.LineFields;
import com.aston.carsorter.infrastructure.io.LineParser;
import java.util.Objects;

public final class UserInputParser implements LineParser<User> {

    private final PasswordHasher hasher;

    public UserInputParser(PasswordHasher hasher) {
        this.hasher = Objects.requireNonNull(hasher, "hasher");
    }

    @Override
    public User parse(String line) {
        String[] parts = LineFields.split(line, 3);
        UserValidator.validateName(parts[0]);
        User.Builder builder = User.builder().name(parts[0]).email(parts[1]);
        if (parts[2].isEmpty()) {
            throw new ValidationException("password", "Пароль не может быть пустым");
        }
        return builder.password(hasher.hash(parts[2])).build();
    }
}
