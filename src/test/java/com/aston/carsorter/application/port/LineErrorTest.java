package com.aston.carsorter.application.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LineErrorTest {

    @Test
    void storesOneBasedLineAndMessage() {
        LineError error = new LineError(1, "Ошибка");
        assertEquals(1, error.line());
        assertEquals("Ошибка", error.message());
    }

    @Test
    void rejectsInvalidLineNumberAndNullMessage() {
        assertThrows(IllegalArgumentException.class, () -> new LineError(0, "Ошибка"));
        assertThrows(IllegalArgumentException.class, () -> new LineError(-1, "Ошибка"));
        assertEquals(
                "message",
                assertThrows(NullPointerException.class, () -> new LineError(1, null))
                        .getMessage());
    }
}
