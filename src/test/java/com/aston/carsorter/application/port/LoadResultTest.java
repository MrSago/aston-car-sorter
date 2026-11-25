package com.aston.carsorter.application.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoadResultTest {

    @Test
    void copiesBothListsAndPreventsModification() {
        List<String> items = new LinkedList<>(List.of("Audi"));
        List<LineError> errors = new LinkedList<>(List.of(new LineError(2, "Некорректная строка")));
        LoadResult<String> result = new LoadResult<>(items, errors);

        items.add("BMW");
        errors.clear();

        assertEquals(List.of("Audi"), result.items());
        assertEquals(List.of(new LineError(2, "Некорректная строка")), result.errors());
        assertThrows(UnsupportedOperationException.class, () -> result.items().add("Kia"));
        assertThrows(UnsupportedOperationException.class, () -> result.errors().clear());
    }

    @Test
    void rejectsNullListsWithComponentNames() {
        assertEquals(
                "items",
                assertThrows(NullPointerException.class, () -> new LoadResult<String>(null, List.of()))
                        .getMessage());
        assertEquals(
                "errors",
                assertThrows(NullPointerException.class, () -> new LoadResult<>(List.of(), null))
                        .getMessage());
    }
}
