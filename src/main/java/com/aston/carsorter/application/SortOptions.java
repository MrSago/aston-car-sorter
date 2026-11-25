// Фиксирует порядок доступных полей и поле по умолчанию.
package com.aston.carsorter.application;

import com.aston.carsorter.domain.field.SortField;
import java.util.List;
import java.util.Objects;

public record SortOptions<T>(List<SortField<T>> fields, SortField<T> defaultField) {

    public SortOptions {
        fields = List.copyOf(Objects.requireNonNull(fields, "fields"));
        Objects.requireNonNull(defaultField, "defaultField");
        if (!fields.contains(defaultField)) {
            throw new IllegalArgumentException("Поле по умолчанию отсутствует в списке: " + defaultField);
        }
    }
}
