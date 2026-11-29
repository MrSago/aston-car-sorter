package com.aston.carsorter.ui;

import java.util.Map;
import javafx.util.StringConverter;

public final class LabelConverter<V> extends StringConverter<V> {

    private final Map<V, String> labels;

    public LabelConverter(Map<V, String> labels) {
        this.labels = Map.copyOf(labels);
    }

    @Override
    public String toString(V value) {
        return value == null ? "" : labels.getOrDefault(value, String.valueOf(value));
    }

    @Override
    public V fromString(String text) {
        return labels.entrySet().stream()
                .filter(entry -> entry.getValue().equals(text))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }
}
