// Параметры сортировки; чётный режим допустим только для числового поля.
package com.aston.carsorter.application;

import com.aston.carsorter.domain.field.NumericField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.util.Objects;

public record SortRequest<T>(
        SortField<T> field, SortDirection direction, SortAlgorithm algorithm, boolean evenOnly) {

    public SortRequest {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(algorithm, "algorithm");
        if (evenOnly && !(field instanceof NumericField<?>)) {
            throw new IllegalArgumentException("Чётная сортировка доступна только для числового поля: " + field);
        }
    }
}
