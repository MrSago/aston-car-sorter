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
        User user = user("анна", "anna@example.com");

        assertEquals(new User("анна", new Email("anna@example.com"), HASH), user);
    }

    @Test
    void rejectsInvalidValuesWithFieldName() {
        assertEquals(
                "name",
                assertThrows(ValidationException.class, () -> user(" ", "a@b.c"))
                        .field());
        assertEquals(
                "email",
                assertThrows(ValidationException.class, () -> user("анна", "anna"))
                        .field());
        assertEquals(
                "email",
                assertThrows(ValidationException.class, () -> user("анна", "anna@host"))
                        .field());
        assertEquals(
                "password",
                assertThrows(
                                ValidationException.class,
                                () -> User.builder().name("анна").email("a@b.c").build())
                        .field());
        assertEquals(
                "password",
                assertThrows(ValidationException.class, () -> new PasswordHash(" "))
                        .field());
    }

    @Test
    void hidesPasswordHashInToString() {
        User user = user("анна", "anna@example.com");

        assertFalse(HASH.toString().contains("secret-hash"));
        assertFalse(user.toString().contains("secret-hash"));
    }

    @Test
    void ordersNaturallyByNameThenEmail() {
        assertTrue(user("анна", "z@b.c").compareTo(user("борис", "a@b.c")) < 0);
        assertTrue(user("анна", "a@b.c").compareTo(user("анна", "b@b.c")) < 0);
    }

    @Test
    void emailFieldComparesByEmailOnly() {
        assertTrue(UserSortField.EMAIL.comparator().compare(user("борис", "a@b.c"), user("анна", "b@b.c")) < 0);
        assertTrue(UserSortField.NAME.comparator().compare(user("борис", "a@b.c"), user("анна", "b@b.c")) > 0);
    }

    @Test
    void passwordFieldComparesByHashValue() {
        User first = User.builder()
                .name("борис")
                .email("a@b.c")
                .password(new PasswordHash("nnn"))
                .build();
        User second = User.builder()
                .name("анна")
                .email("a@b.c")
                .password(new PasswordHash("ooo"))
                .build();

        assertTrue(UserSortField.PASSWORD.comparator().compare(first, second) < 0);
    }
}
