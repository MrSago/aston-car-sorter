package com.aston.carsorter.application.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class DataExceptionsTest {

    @Test
    void loadExceptionSupportsMessageAndCause() {
        RuntimeException cause = new RuntimeException("причина");
        DataLoadException simple = new DataLoadException("файл не найден");
        DataLoadException withCause = new DataLoadException("не удалось прочитать файл", cause);

        assertEquals("файл не найден", simple.getMessage());
        assertEquals("не удалось прочитать файл", withCause.getMessage());
        assertSame(cause, withCause.getCause());
    }

    @Test
    void saveExceptionPreservesMessageAndCause() {
        RuntimeException cause = new RuntimeException("причина");
        DataSaveException exception = new DataSaveException("не удалось записать файл", cause);

        assertEquals("не удалось записать файл", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
