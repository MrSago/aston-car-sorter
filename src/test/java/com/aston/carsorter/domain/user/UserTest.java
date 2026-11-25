package com.aston.carsorter.domain.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.domain.ValidationException;
import org.junit.jupiter.api.Test;

class UserTest {

    private static final PasswordHash HASH = new PasswordHash("frperg");

    private static User user(String name, String email) {
        return User.builder().name(name).email(email).password(HASH).build();
    }

    @Test
    void buildsValidUser() {
        User user = user("Анна", "anna@example.com");

        assertEquals(new User("Анна", new Email("anna@example.com"), HASH), user);
    }

    @Test
    void rejectsInvalidValuesWithFieldName() {
        assertEquals(
                "name",
                assertThrows(ValidationException.class, () -> user(" ", "a@b.c"))
                        .field());
        assertEquals(
                "email",
                assertThrows(ValidationException.class, () -> user("Анна", "anna"))
                        .field());
        assertEquals(
                "email",
                assertThrows(ValidationException.class, () -> user("Анна", "anna@host"))
                        .field());
        assertEquals(
                "password",
                assertThrows(
                                ValidationException.class,
                                () -> User.builder().name("Анна").email("a@b.c").build())
                        .field());
        assertEquals(
                "password",
                assertThrows(ValidationException.class, () -> new PasswordHash(" "))
                        .field());
    }

    @Test
    void hidesPasswordHashInToString() {
        User user = user("Анна", "anna@example.com");

        assertFalse(HASH.toString().contains("secret-hash"));
        assertFalse(user.toString().contains("secret-hash"));
    }

    @Test
    void ordersNaturallyByNameThenEmail() {
        assertTrue(user("Анна", "z@b.c").compareTo(user("Борис", "a@b.c")) < 0);
        assertTrue(user("Анна", "a@b.c").compareTo(user("Анна", "b@b.c")) < 0);
    }

    @Test
    void emailFieldComparesByEmailOnly() {
        assertTrue(UserSortField.EMAIL.comparator().compare(user("Борис", "a@b.c"), user("Анна", "b@b.c")) < 0);
        assertTrue(UserSortField.NAME.comparator().compare(user("Борис", "a@b.c"), user("Анна", "b@b.c")) > 0);
    }

    @Test
    void passwordFieldComparesByHashValue() {
        User first = User.builder()
                .name("Борис")
                .email("a@b.c")
                .password(new PasswordHash("nnn"))
                .build();
        User second = User.builder()
                .name("Анна")
                .email("a@b.c")
                .password(new PasswordHash("ooo"))
                .build();

        assertTrue(UserSortField.PASSWORD.comparator().compare(first, second) < 0);
    }
}
