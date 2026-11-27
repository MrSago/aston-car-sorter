package com.aston.carsorter.infrastructure.user;

import com.aston.carsorter.domain.user.PasswordHasher;
import com.aston.carsorter.domain.user.User;
import com.aston.carsorter.infrastructure.io.Generator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class RandomUserGenerator implements Generator<User> {

    private static final List<Person> PEOPLE = List.of(
            new Person("Александр", "alexander"),
            new Person("Анна", "anna"),
            new Person("Борис", "boris"),
            new Person("Виктория", "victoria"),
            new Person("Дмитрий", "dmitry"),
            new Person("Екатерина", "ekaterina"),
            new Person("Иван", "ivan"),
            new Person("Мария", "maria"),
            new Person("Никита", "nikita"),
            new Person("Ольга", "olga"),
            new Person("Сергей", "sergey"),
            new Person("Татьяна", "tatiana"));
    private static final List<String> DOMAINS = List.of("example.com", "mail.test", "aston.test");
    private static final int MAX_SUFFIX = 999;
    private static final String PASSWORD_SYMBOLS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 12;

    private final RandomGenerator random;
    private final PasswordHasher hasher;

    public RandomUserGenerator(RandomGenerator random, PasswordHasher hasher) {
        this.random = Objects.requireNonNull(random, "random");
        this.hasher = Objects.requireNonNull(hasher, "hasher");
    }

    @Override
    public User next() {
        Person person = PEOPLE.get(random.nextInt(PEOPLE.size()));
        String domain = DOMAINS.get(random.nextInt(DOMAINS.size()));
        int suffix = random.nextInt(1, MAX_SUFFIX + 1);
        return User.builder()
                .name(person.name())
                .email(person.login() + suffix + "@" + domain)
                .password(hasher.hash(randomPassword()))
                .build();
    }

    private String randomPassword() {
        int length = random.nextInt(MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH + 1);
        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            password.append(PASSWORD_SYMBOLS.charAt(random.nextInt(PASSWORD_SYMBOLS.length())));
        }
        return password.toString();
    }

    private record Person(String name, String login) {}
}
