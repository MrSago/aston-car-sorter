package com.aston.carsorter.handleUnitTest;

import com.aston.carsorter.exception.ValidationException;

public class ValidationExceptionTest {

    public static void run() {
        messagePreserved();
        isRuntimeException();
        System.out.println("  ✔ ValidationExceptionTest");
    }

    private static void messagePreserved() {
        ValidationException e = new ValidationException("Ошибка валидации");
        Assert.assertEquals("Ошибка валидации", e.getMessage());
    }

    private static void isRuntimeException() {
        Assert.assertTrue(RuntimeException.class.isAssignableFrom(
                ValidationException.class));
    }
}