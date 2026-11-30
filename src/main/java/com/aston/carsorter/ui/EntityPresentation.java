package com.aston.carsorter.ui;

import com.aston.carsorter.domain.field.SortField;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record EntityPresentation<T>(
        String title, String inputHint, List<Column<T>> columns, Map<SortField<T>, String> fieldLabels) {

    public EntityPresentation {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(inputHint, "inputHint");
        columns = List.copyOf(columns);
        fieldLabels = Map.copyOf(fieldLabels);
    }
}
