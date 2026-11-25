// Дописывает элементы в файл в формате, заданном форматтером.
package com.aston.carsorter.infrastructure.io;

import com.aston.carsorter.application.port.DataSaveException;
import com.aston.carsorter.application.port.ItemSink;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;

public final class FileItemSink<T> implements ItemSink<T> {

    private final Path path;
    private final LineFormatter<T> formatter;

    public FileItemSink(Path path, LineFormatter<T> formatter) {
        this.path = Objects.requireNonNull(path, "path");
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    @Override
    public void append(List<T> items) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(
                    path,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND,
                    StandardOpenOption.WRITE)) {
                for (T item : items) {
                    writer.write(formatter.format(item));
                    writer.newLine();
                }
            }
        } catch (IOException exception) {
            throw new DataSaveException("Не удалось записать файл " + path, exception);
        }
    }
}
