// Определяет прямой или обратный порядок сравнения.
package com.aston.carsorter.application;

import java.util.Comparator;

public enum SortDirection {
    ASCENDING,
    DESCENDING;

    public <T> Comparator<T> apply(Comparator<T> order) {
        return this == ASCENDING ? order : order.reversed();
    }
}
