package com.aston.carsorter.infrastructure.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aston.carsorter.domain.ValidationException;
import org.junit.jupiter.api.Test;

class LineFieldsTest {

    @Test
    void splitPreservesEmptyFieldsIncludingTrailingField() {
        assertArrayEquals(new String[] {"a", "", "c", ""}, LineFields.split("a;;c;", 4));
    }

    @Test
    void splitStripsWhitespaceFromEveryField() {
        assertArrayEquals(new String[] {"Audi", "", "2010"}, LineFields.split("  Audi ;   ; 2010  ", 3));
    }

    @Test
    void splitReportsFieldAndExactMessageOnWrongCount() {
        ValidationException error =
                assertThrows(ValidationException.class, () -> LineFields.split("one;two", 3));
        assertEquals("line", error.field());
        assertEquals("Ожидается полей через \";\": 3, получено: 2", error.getMessage());
    }

    @Test
    void parseIntAcceptsSignedInteger() {
        assertEquals(123, LineFields.parseInt("123", "power", "Мощность"));
        assertEquals(-7, LineFields.parseInt("-7", "power", "Мощность"));
    }

    @Test
    void parseIntReportsFieldAndExactMessageOnInvalidNumber() {
        ValidationException error =
                assertThrows(ValidationException.class, () -> LineFields.parseInt("abc", "power", "Значение"));
        assertEquals("power", error.field());
        assertEquals("Значение - не целое число: \"abc\"", error.getMessage());
    }

    @Test
    void parseIntReportsOutOfRangeIntegerAsInvalid() {
        ValidationException error = assertThrows(
                ValidationException.class,
                () -> LineFields.parseInt("2147483648", "year", "Год"));
        assertEquals("year", error.field());
        assertEquals("Год - не целое число: \"2147483648\"", error.getMessage());
    }

    @Test
    void joinUsesSpecifiedSeparator() {
        assertEquals(";", LineFields.SEPARATOR);
        assertEquals("Audi;200;2010", LineFields.join("Audi", "200", "2010"));
        assertEquals("Audi;;2010", LineFields.join("Audi", "", "2010"));
        assertEquals("", LineFields.join());
    }
}
