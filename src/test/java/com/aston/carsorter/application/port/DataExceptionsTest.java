package com.aston.carsorter.application.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class DataExceptionsTest {

    @Test
    void loadExceptionSupportsMessageAndCause() {
        RuntimeException cause = new RuntimeException("Причина");
        DataLoadException simple = new DataLoadException("Файл не найден");
        DataLoadException withCause = new DataLoadException("Не удалось прочитать файл", cause);

        assertEquals("Файл не найден", simple.getMessage());
        assertEquals("Не удалось прочитать файл", withCause.getMessage());
        assertSame(cause, withCause.getCause());
    }

    @Test
    void saveExceptionPreservesMessageAndCause() {
        RuntimeException cause = new RuntimeException("Причина");
        DataSaveException exception = new DataSaveException("Не удалось записать файл", cause);

        assertEquals("Не удалось записать файл", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
