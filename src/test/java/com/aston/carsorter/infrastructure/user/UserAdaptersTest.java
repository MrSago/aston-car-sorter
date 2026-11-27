package com.aston.carsorter.infrastructure.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.ValidationException;
import com.aston.carsorter.domain.user.Email;
import com.aston.carsorter.domain.user.PasswordHash;
import com.aston.carsorter.domain.user.PasswordHasher;
import com.aston.carsorter.domain.user.User;
import java.util.List;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class UserAdaptersTest {

    private final CountingHasher hasher = new CountingHasher();

    @Test
    void storageCodecRoundTripsHash() {
        UserStorageCodec codec = new UserStorageCodec();
        User user = new User("Анна", new Email("anna@example.com"), new PasswordHash("frperg"));

        assertEquals("Анна;anna@example.com;frperg", codec.format(user));
        assertEquals(user, codec.parse(codec.format(user)));
    }

    @Test
    void inputParserHashesPassword() {
        User user = new UserInputParser(hasher).parse("Анна;anna@example.com;secret");

        assertEquals("hash:secret", user.password().value());
        assertEquals(List.of("secret"), hasher.passwords);
    }

    @Test
    void inputParserValidatesBeforeHashing() {
        UserInputParser parser = new UserInputParser(hasher);

        assertEquals(
                "name",
                assertThrows(ValidationException.class, () -> parser.parse(" ;a@b.c;x"))
                        .field());
        assertEquals(
                "email",
                assertThrows(ValidationException.class, () -> parser.parse("Анна;bad;x"))
                        .field());
        assertEquals(
                "password",
                assertThrows(ValidationException.class, () -> parser.parse("Анна;a@b.c; "))
                        .field());
        assertTrue(hasher.passwords.isEmpty());
    }

    @Test
    void generatorHashesRandomPasswords() {
        RandomUserGenerator generator = new RandomUserGenerator(new SplittableRandom(3), hasher);

        for (int i = 0; i < 50; i++) {
            User user = generator.next();

            assertEquals("hash:" + hasher.passwords.getLast(), user.password().value());
        }

        assertEquals(50, hasher.passwords.size());
        assertTrue(hasher.passwords.stream().allMatch(password -> password.matches("[A-Za-z0-9]{8,12}")));
        assertTrue(hasher.passwords.stream().distinct().count() > 1);
    }

    private static final class CountingHasher implements PasswordHasher {

        private final List<String> passwords = new CustomList<>();

        @Override
        public PasswordHash hash(String raw) {
            passwords.add(raw);
            return new PasswordHash("hash:" + raw);
        }
    }
}
