package com.aston.carsorter.infrastructure.user;

import com.aston.carsorter.domain.user.PasswordHash;
import com.aston.carsorter.domain.user.User;
import com.aston.carsorter.infrastructure.io.LineCodec;
import com.aston.carsorter.infrastructure.io.LineFields;

public final class UserStorageCodec implements LineCodec<User> {

    @Override
    public User parse(String line) {
        String[] parts = LineFields.split(line, 3);
        return User.builder()
                .name(parts[0])
                .email(parts[1])
                .password(new PasswordHash(parts[2]))
                .build();
    }

    @Override
    public String format(User user) {
        return LineFields.join(
                user.name(), user.email().value(), user.password().value());
    }
}
