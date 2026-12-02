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
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class DefaultItemSource<T> implements ItemSource<T> {

    private final LineParser<T> storageParser;
    private final LineParser<T> inputParser;
    private final Generator<T> generator;

    public DefaultItemSource(LineParser<T> storageParser, LineParser<T> inputParser, Generator<T> generator) {
        this.storageParser = Objects.requireNonNull(storageParser, "storageParser");
        this.inputParser = Objects.requireNonNull(inputParser, "inputParser");
        this.generator = Objects.requireNonNull(generator, "generator");
    }

    @Override
    public LoadResult<T> load(LoadRequest request) {
        return switch (request) {
            case LoadRequest.FromFile(Path path) -> parseLines(readLines(path), storageParser);
            case LoadRequest.Manual(String text) -> parseLines(text.lines().toList(), inputParser);
            case LoadRequest.Generated(int count) -> generate(count);
        };
    }

    private List<String> readLines(Path path) {
        try (Stream<String> lines = Files.lines(path, StandardCharsets.UTF_8)) {
            return lines.toList();
        } catch (NoSuchFileException e) {
            throw new DataLoadException("файл не найден: " + path, e);
        } catch (IOException | UncheckedIOException e) {
            throw new DataLoadException("не удалось прочитать файл " + path + " как UTF-8", e);
        }
    }

    private LoadResult<T> generate(int count) {
        List<T> items = Stream.generate(generator::next).limit(count).collect(Collectors.toCollection(CustomList::new));
        return new LoadResult<>(items, List.of());
    }

    private LoadResult<T> parseLines(List<String> lines, LineParser<T> parser) {
        List<T> items = new CustomList<>();
        List<LineError> errors = new CustomList<>();
        IntStream.range(0, lines.size())
                .filter(index -> !lines.get(index).strip().isEmpty())
                .forEach(index -> {
                    try {
                        items.add(parser.parse(lines.get(index).strip()));
                    } catch (ValidationException e) {
                        errors.add(new LineError(index + 1, e.getMessage()));
                    }
                });
        return new LoadResult<>(items, errors);
    }
}
