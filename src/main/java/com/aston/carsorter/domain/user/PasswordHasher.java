package com.aston.carsorter.domain.user;

public interface PasswordHasher {

    PasswordHash hash(String raw);
}
