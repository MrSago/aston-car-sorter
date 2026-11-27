package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

final class SortingUtils {
    private SortingUtils() {}

    static <T> boolean isInvalidOrSorted(List<T> items, Comparator<? super T> order) {
        Objects.requireNonNull(order, "Компаратор не может быть null");
        return items == null || items.size() <= 1;
    }

    static <T> void swap(List<T> items, int i, int j) {
        if (i != j) {
            T temp = items.set(i, items.get(j));
            items.set(j, temp);
        }
    }
}
