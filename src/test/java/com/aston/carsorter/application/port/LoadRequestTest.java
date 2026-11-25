package com.aston.carsorter.application.port;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class LoadRequestTest {

    @Test
    void fromFileRetainsPathAndRejectsNull() {
        Path path = Path.of("cars.txt");
        LoadRequest request = new LoadRequest.FromFile(path);
        assertEquals(path, assertInstanceOf(LoadRequest.FromFile.class, request).path());
        assertEquals(
                "path",
                assertThrows(NullPointerException.class, () -> new LoadRequest.FromFile(null))
                        .getMessage());
    }

    @Test
    void generatedRequiresPositiveCountWithoutUpperLimit() {
        assertEquals(1, new LoadRequest.Generated(1).count());
        assertEquals(100_000, new LoadRequest.Generated(100_000).count());
        assertEquals(
                "Количество должно быть больше 0: 0",
                assertThrows(IllegalArgumentException.class, () -> new LoadRequest.Generated(0))
                        .getMessage());
        assertEquals(
                "Количество должно быть больше 0: -1",
                assertThrows(IllegalArgumentException.class, () -> new LoadRequest.Generated(-1))
                        .getMessage());
    }

    @Test
    void manualAcceptsEmptyTextAndRejectsNull() {
        assertEquals("", new LoadRequest.Manual("").text());
        assertEquals(
                "text",
                assertThrows(NullPointerException.class, () -> new LoadRequest.Manual(null))
                        .getMessage());
    }
}
