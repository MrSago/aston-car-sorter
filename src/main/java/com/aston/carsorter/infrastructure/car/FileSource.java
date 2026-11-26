package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.application.port.DataSource;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.DataLoadException;
import com.aston.carsorter.domain.car.Car;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Serial;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class FileSource<T> implements DataSource<T> {

    private static final String SECTION_PREFIX = "#";

    private final Path filePath;
    private final RecordParser<T> parser;

    public FileSource(Path filePath, RecordParser<T> parser) {
        this.filePath = Objects.requireNonNull(filePath, "путь к файлу не может быть null");
        this.parser = Objects.requireNonNull(parser, "парсер записей (parser) не может быть null");
    }

    @Override
    public SimpleList<T> load(int count) throws DataLoadException {
        if (count <= 0) {
            throw new IllegalArgumentException("количество элементов должно быть больше нуля: " + count);
        }

        if (!Files.exists(filePath) || !Files.isRegularFile(filePath)) {
            throw new DataLoadException("файл не найден или не является обычным файлом: " + filePath);
        }

        SimpleList<T> result = new CustomList<>();

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            SequentialFileCursor cursor = new SequentialFileCursor(reader, count);
            Stream.generate(() -> createNext(cursor)).limit(count).forEach(result::add);
        } catch (InternalDataLoadSignal signal) {
            throw signal.cause;
        } catch (IOException e) {
            throw new DataLoadException("ошибка ввода-вывода при чтении файла: " + filePath, e);
        }

        return result;
    }

    private T createNext(SequentialFileCursor cursor) {
        try {
            while (true) {
                String rawLine = cursor.readNextLine();
                if (rawLine == null) {
                    throw new DataLoadException("недостаточно записей в файле: запрошено " + cursor.expectedCount
                            + ", найдено " + cursor.loadedCount);
                }

                String trimmed = rawLine.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                if (trimmed.startsWith(SECTION_PREFIX)) {
                    String section = trimmed.substring(SECTION_PREFIX.length()).trim();
                    if (section.isEmpty()) {
                        throw new DataLoadException(
                                "строка " + cursor.lineNumber + ": пустой заголовок секции после '#'");
                    }
                    cursor.currentSection = section;
                    continue;
                }

                T item = parser.parseFileRecord(trimmed, cursor.currentSection, cursor.lineNumber);
                cursor.loadedCount++;
                return item;
            }
        } catch (DataLoadException e) {
            throw new InternalDataLoadSignal(e);
        } catch (IOException e) {
            throw new InternalDataLoadSignal(
                    new DataLoadException("ошибка чтения строки " + cursor.lineNumber + " файла: " + filePath, e));
        }
    }

    private static final class SequentialFileCursor {

        private final BufferedReader reader;
        private final int expectedCount;
        private String currentSection;
        private int lineNumber;
        private int loadedCount;

        private SequentialFileCursor(BufferedReader reader, int expectedCount) {
            this.reader = reader;
            this.expectedCount = expectedCount;
        }

        private String readNextLine() throws IOException {
            String line = reader.readLine();
            if (line != null) {
                lineNumber++;
            }
            return line;
        }
    }

    private static final class InternalDataLoadSignal extends RuntimeException {

        @Serial
        private static final long serialVersionUID = 1L;

        private final DataLoadException cause;

        private InternalDataLoadSignal(DataLoadException cause) {
            super(cause);
            this.cause = cause;
        }
    }
}
