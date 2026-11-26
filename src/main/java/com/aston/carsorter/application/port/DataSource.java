package com.aston.carsorter.application.port;

import com.aston.carsorter.domain.DataLoadException;
import com.aston.carsorter.domain.OperationCancelledException;
import java.util.List;

/**
 * Обобщённый порт загрузки данных. Модели данных могут быть разными,
 * но контракт загрузки — общий: загрузить ровно {@code count} элементов.
 *
 * @param <T> тип загружаемой модели
 */
@FunctionalInterface
public interface DataSource<T> {

    /**
     * Загружает ровно {@code count} элементов.
     *
     * @param count количество элементов, должно быть > 0
     * @return список загруженных элементов (реализации возвращают {@code CustomList})
     * @throws IllegalArgumentException       если {@code count <= 0}
     * @throws DataLoadException              при сбое загрузки данных
     * @throws OperationCancelledException    если операция отменена пользователем
     */
    List<T> load(int count) throws DataLoadException, OperationCancelledException;
}
