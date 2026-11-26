package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.application.port.DataSource;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.OperationCancelledException;
import com.aston.carsorter.domain.car.Car;
import java.io.Serial;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;


public class ManualSource<T> implements DataSource<T> {

    private static final String CANCEL_COMMAND = "0";

    private final Supplier<String> readLine;
    private final Consumer<String> warning;
    private final RecordParser<T> parser;

    public ManualSource(Supplier<String> readLine, Consumer<String> warning, RecordParser<T> parser) {
        this.readLine = Objects.requireNonNull(readLine, "функция чтения строк (readLine) не может быть null");
        this.warning = Objects.requireNonNull(warning, "функция вывода предупреждений (warning) не может быть null");
        this.parser = Objects.requireNonNull(parser, "парсер записей (parser) не может быть null");
    }

    @Override
    public SimpleList<T> load(int count) throws OperationCancelledException {
        if (count <= 0) {
            throw new IllegalArgumentException("количество элементов должно быть больше нуля: " + count);
        }

        SimpleList<T> result = new CustomList<>();
        try {
            Stream.generate(this::createNext).limit(count).forEach(result::add);
        } catch (InternalCancelSignal cancel) {
            throw cancel.cause;
        }

        return result;
    }

    private T createNext() {
        while (true) {
            String line = readLine.get();
            if (line == null) {
                throw new InternalCancelSignal(
                        new OperationCancelledException("поток ввода завершён (получен null). Загрузка прервана."));
            }

            if (CANCEL_COMMAND.equals(line.trim())) {
                throw new InternalCancelSignal(
                        new OperationCancelledException("ручной ввод отменён пользователем (команда '0')."));
            }

            try {
                return parser.parseManual(line);
            } catch (IllegalArgumentException e) {
                warning.accept(
                        "некорректный ввод: " + e.getMessage() + ". повторите ввод записи (или '0' для отмены):");
            }
        }
    }

    private static final class InternalCancelSignal extends RuntimeException {

        @Serial
        private static final long serialVersionUID = 1L;

        private final OperationCancelledException cause;

        private InternalCancelSignal(OperationCancelledException cause) {
            super(cause);
            this.cause = cause;
        }
    }
}
