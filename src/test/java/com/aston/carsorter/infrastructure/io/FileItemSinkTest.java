package com.aston.carsorter.infrastructure.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aston.carsorter.application.port.DataSaveException;
import com.aston.carsorter.application.port.LoadRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileItemSinkTest {

    @TempDir
    Path tempDir;

    @Test
    void appendsUtf8LinesInNewNestedDirectoryAndCanReloadThem() throws IOException {
        Path file = tempDir.resolve("nested").resolve("results.txt");
        LineCodec<String> codec = new LineCodec<>() {
            @Override
            public String parse(String line) {
                return line.substring("Модель: ".length());
            }

            @Override
            public String format(String item) {
                return "Модель: " + item;
            }
        };
        FileItemSink<String> sink = new FileItemSink<>(file, codec);

        sink.append(List.of("Лада", "Волга"));
        sink.append(List.of("Москвич"));

        assertEquals(
                List.of("Модель: Лада", "Модель: Волга", "Модель: Москвич"),
                Files.readAllLines(file, StandardCharsets.UTF_8));
        DefaultItemSource<String> source = new DefaultItemSource<>(codec, codec, () -> "");
        assertEquals(
                List.of("Лада", "Волга", "Москвич"),
                source.load(new LoadRequest.FromFile(file)).items());
    }

    @Test
    void writeErrorReportsExactMessageAndCause() throws IOException {
        Path directory = tempDir.resolve("already-directory");
        Files.createDirectories(directory);
        FileItemSink<String> sink = new FileItemSink<>(directory, item -> item);

        DataSaveException error =
                assertThrows(DataSaveException.class, () -> sink.append(List.of("value")));

        assertEquals("Не удалось записать файл " + directory, error.getMessage());
        assertInstanceOf(IOException.class, error.getCause());
    }

    @Test
    void writesPathWithoutParent() throws IOException {
        try (FileSystem fileSystem =
                FileSystems.newFileSystem(tempDir.resolve("output.zip"), Map.of("create", "true"))) {
            Path file = fileSystem.getPath("results.txt");
            assertNull(file.getParent());

            new FileItemSink<String>(file, item -> item).append(List.of("Тест"));

            assertEquals(List.of("Тест"), Files.readAllLines(file, StandardCharsets.UTF_8));
        }
    }

    @Test
    void constructorRejectsNullArgumentsByName() {
        Path file = tempDir.resolve("results.txt");
        LineFormatter<String> formatter = item -> item;

        assertEquals(
                "path",
                assertThrows(NullPointerException.class, () -> new FileItemSink<>(null, formatter))
                        .getMessage());
        assertEquals(
                "formatter",
                assertThrows(NullPointerException.class, () -> new FileItemSink<>(file, null))
                        .getMessage());
    }
}
