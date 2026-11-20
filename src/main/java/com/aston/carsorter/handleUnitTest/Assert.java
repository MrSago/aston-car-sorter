package com.aston.carsorter.handleUnitTest;

import java.util.Objects;

public final class Assert {

    private Assert() {}

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(
                    "expected=" + expected + ", actual=" + actual);
        }
    }

    public static void assertNotEquals(Object unexpected, Object actual) {
        if (Objects.equals(unexpected, actual)) {
            throw new AssertionError(
                    "expected NOT equal to " + unexpected);
        }
    }

    public static void assertTrue(boolean condition) {
        if (!condition) {
            throw new AssertionError("expected true, got false");
        }
    }

    public static void assertFalse(boolean condition) {
        if (condition) {
            throw new AssertionError("expected false, got true");
        }
    }

    public static void assertNull(Object actual) {
        if (actual != null) {
            throw new AssertionError("expected null, actual=" + actual);
        }
    }

    public static void assertNotNull(Object actual) {
        if (actual == null) {
            throw new AssertionError("expected not null");
        }
    }

    public static <T extends Throwable> T assertThrows(
            Class<T> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return expectedType.cast(t);
            }
            throw new AssertionError(
                    "expected " + expectedType.getSimpleName()
                            + ", but got " + t.getClass().getSimpleName()
                            + ": " + t.getMessage(), t);
        }
        throw new AssertionError(
                "expected " + expectedType.getSimpleName() + ", but nothing thrown");
    }
}