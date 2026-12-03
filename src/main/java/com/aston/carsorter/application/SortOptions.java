package com.aston.carsorter.application;

import com.aston.carsorter.domain.field.SortField;
import java.util.List;
import java.util.Objects;

public record SortOptions<T>(List<SortField<T>> fields, SortField<T> defaultField) {

    public SortOptions {
        fields = List.copyOf(fields);
        Objects.requireNonNull(defaultField, "defaultField");
        if (!fields.contains(defaultField)) {
            throw new IllegalArgumentException("поле по умолчанию отсутствует в списке: " + defaultField);
        }
    }
}
