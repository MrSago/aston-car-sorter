package com.aston.carsorter.handleUnitTest;

import java.io.IOException;

import com.aston.carsorter.exception.DataLoadException;

public class DataLoadExceptionTest {

    public static void run() {
        messageFixed();
        causePreserved();
        causeIsOriginalInstance();
        noConstructorWithoutCause();
        System.out.println("  ✔ DataLoadExceptionTest");
    }

    private static void messageFixed() {
        DataLoadException e = new DataLoadException(new IOException("disk full"));
        Assert.assertEquals("Ошибка загрузки", e.getMessage());
    }

    private static void causePreserved() {
        IOException cause = new IOException("disk full");
        DataLoadException e = new DataLoadException(cause);
        Assert.assertNotNull(e.getCause());
        Assert.assertEquals("disk full", e.getCause().getMessage());
    }

    private static void causeIsOriginalInstance() {
        IOException cause = new IOException("disk full");
        DataLoadException e = new DataLoadException(cause);
        Assert.assertTrue(e.getCause() == cause);
    }

    private static void noConstructorWithoutCause() {
        // Проверяем, что конструктора без аргументов нет — через рефлексию.
        try {
            DataLoadException.class.getConstructor();
            throw new AssertionError("Ожидали, что конструктора без аргументов нет");
        } catch (NoSuchMethodException ok) {
            // ок
        }
    }
}
