package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;

public interface SortStrategy<T> {
    void sort(CustomList<T> list, Comparator<? super T> comparator);
    default boolean isNotSortable(CustomList<T> list) {
        return list == null || list.size() <= 1;
    }
}
