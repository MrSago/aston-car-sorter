package com.aston.carsorter.infrastructure.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aston.carsorter.application.port.DataLoadException;
import com.aston.carsorter.application.port.LineError;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.application.port.LoadResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DefaultItemSourceTest {

    @TempDir
    Path tempDir;

    private static LineParser<Integer> numberParser() {
        return line -> LineFields.parseInt(line, "value", "Значение");
    }

    @Test
    void fileSkipsBlankAndInvalidLinesWithoutLosingLineNumbers() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.writeString(file, "1\n\n  2  \nabc\n3\nx", StandardCharsets.UTF_8);
        DefaultItemSource<Integer> source =
                new DefaultItemSource<>(numberParser(), numberParser(), () -> 0);

        LoadResult<Integer> result = source.load(new LoadRequest.FromFile(file));

        assertEquals(List.of(1, 2, 3), result.items());
        assertEquals(
                List.of(
                        new LineError(4, "Значение - не целое число: \"abc\""),
                        new LineError(6, "Значение - не целое число: \"x\"")),
                result.errors());
    }

    @Test
    void missingFileReportsExactMessage() {
        Path file = tempDir.resolve("missing.txt");
        DefaultItemSource<Integer> source =
                new DefaultItemSource<>(numberParser(), numberParser(), () -> 0);

        DataLoadException error =
                assertThrows(DataLoadException.class, () -> source.load(new LoadRequest.FromFile(file)));

        assertEquals("Файл не найден: " + file, error.getMessage());
    }

    @Test
    void malformedUtf8IsReadError() throws IOException {
        Path file = tempDir.resolve("invalid.txt");
        Files.write(file, new byte[] {(byte) 0xC0, (byte) 0xFF});
        DefaultItemSource<Integer> source =
                new DefaultItemSource<>(numberParser(), numberParser(), () -> 0);

        DataLoadException error =
                assertThrows(DataLoadException.class, () -> source.load(new LoadRequest.FromFile(file)));

        assertEquals("Не удалось прочитать файл " + file + " как UTF-8", error.getMessage());
    }

    @Test
    void manualInputUsesInputParserAndCountsBothLineEndingFormats() {
        LineParser<Integer> storageParser = line -> {
            throw new AssertionError("Использован файловый парсер");
        };
        DefaultItemSource<Integer> source =
                new DefaultItemSource<>(storageParser, numberParser(), () -> 0);

        LoadResult<Integer> result = source.load(new LoadRequest.Manual(" 1 \r\n \r\nabc\n3"));

        assertEquals(List.of(1, 3), result.items());
        assertEquals(List.of(new LineError(3, "Значение - не целое число: \"abc\"")), result.errors());
    }

    @Test
    void generationCallsGeneratorExactlyCountTimesAndHasNoErrors() {
        AtomicInteger calls = new AtomicInteger();
        DefaultItemSource<Integer> source =
                new DefaultItemSource<>(numberParser(), numberParser(), calls::incrementAndGet);

        LoadResult<Integer> result = source.load(new LoadRequest.Generated(3));

        assertEquals(List.of(1, 2, 3), result.items());
        assertEquals(3, calls.get());
        assertEquals(List.of(), result.errors());
    }

    @Test
    void parserProgrammingErrorIsNotConvertedToLineError() {
        IllegalStateException failure = new IllegalStateException("Ошибка программы");
        DefaultItemSource<Integer> source = new DefaultItemSource<>(
                numberParser(),
                line -> {
                    throw failure;
                },
                () -> 0);

        assertSame(
                failure,
                assertThrows(
                        IllegalStateException.class,
                        () -> source.load(new LoadRequest.Manual("1"))));
    }

    @Test
    void constructorRejectsEachNullDependencyByName() {
        LineParser<Integer> parser = numberParser();
        Generator<Integer> generator = () -> 1;

        assertEquals(
                "storageParser",
                assertThrows(
                                NullPointerException.class,
                                () -> new DefaultItemSource<>(null, parser, generator))
                        .getMessage());
        assertEquals(
                "inputParser",
                assertThrows(
                                NullPointerException.class,
                                () -> new DefaultItemSource<>(parser, null, generator))
                        .getMessage());
        assertEquals(
                "generator",
                assertThrows(
                                NullPointerException.class,
                                () -> new DefaultItemSource<>(parser, parser, null))
                        .getMessage());
    }
}
