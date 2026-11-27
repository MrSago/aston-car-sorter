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
    void manualAcceptsEmptyTextAndRejectsNull() {
        assertEquals("", new LoadRequest.Manual("").text());
        assertEquals(
                "text",
                assertThrows(NullPointerException.class, () -> new LoadRequest.Manual(null))
                        .getMessage());
    }
}
