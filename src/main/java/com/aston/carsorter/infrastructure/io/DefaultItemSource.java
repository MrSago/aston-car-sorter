// Сохраняет корректные элементы и ошибки строк раздельно при загрузке из разных источников.
package com.aston.carsorter.infrastructure.io;

import com.aston.carsorter.application.port.DataLoadException;
import com.aston.carsorter.application.port.ItemSource;
import com.aston.carsorter.application.port.LineError;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.application.port.LoadResult;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.ValidationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;

public final class DefaultItemSource<T> implements ItemSource<T> {

    private final LineParser<T> storageParser;
    private final LineParser<T> inputParser;
    private final Generator<T> generator;

    public DefaultItemSource(
            LineParser<T> storageParser, LineParser<T> inputParser, Generator<T> generator) {
        this.storageParser = Objects.requireNonNull(storageParser, "storageParser");
        this.inputParser = Objects.requireNonNull(inputParser, "inputParser");
        this.generator = Objects.requireNonNull(generator, "generator");
    }

    @Override
    public LoadResult<T> load(LoadRequest request) {
        return switch (request) {
            case LoadRequest.FromFile file -> loadFile(file.path());
            case LoadRequest.Manual manual -> parseLines(manual.text().lines(), inputParser);
            case LoadRequest.Generated generated -> generate(generated.count());
        };
    }

    private LoadResult<T> loadFile(Path path) {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return parseLines(lines, storageParser);
        } catch (NoSuchFileException exception) {
            throw new DataLoadException("Файл не найден: " + path, exception);
        } catch (IOException | UncheckedIOException exception) {
            throw new DataLoadException("Не удалось прочитать файл " + path + " как UTF-8", exception);
        }
    }

    private LoadResult<T> parseLines(Stream<String> lines, LineParser<T> parser) {
        CustomList<T> items = new CustomList<>();
        CustomList<LineError> errors = new CustomList<>();
        Iterator<String> iterator = lines.iterator();
        int number = 0;
        while (iterator.hasNext()) {
            String line = iterator.next().strip();
            number++;
            if (line.isEmpty()) {
                continue;
            }
            try {
                items.add(parser.parse(line));
            } catch (ValidationException exception) {
                errors.add(new LineError(number, exception.getMessage()));
            }
        }
        return new LoadResult<>(items, errors);
    }

    private LoadResult<T> generate(int count) {
        CustomList<T> items = new CustomList<>();
        for (int i = 0; i < count; i++) {
            items.add(generator.next());
        }
        return new LoadResult<>(items, new CustomList<>());
    }
}
