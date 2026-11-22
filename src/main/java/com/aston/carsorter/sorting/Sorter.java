package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;

@FunctionalInterface
public interface Sorter<T> {

    void sort(List<T> items, Comparator<? super T> order);
}
