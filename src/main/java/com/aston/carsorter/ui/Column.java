package com.aston.carsorter.ui;

import java.util.Objects;
import java.util.function.Function;

public record Column<T>(String title, Function<T, String> value) {

    public Column {
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(value, "value");
    }
}
