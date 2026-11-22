package com.aston.carsorter.sorting;

import static java.util.Collections.swap;

import java.util.Comparator;
import java.util.List;

public class QuickSorter<T> implements Sorter<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> order) {
        quickSort(list, 0, list.size() - 1, order);
    }

    private void quickSort(List<T> list, int low, int high, Comparator<? super T> comparator) {
        if (low < high) {
            T pivot = list.get(high);
            int i = low;

            for (int j = low; j < high; j++) {
                if (comparator.compare(list.get(j), pivot) <= 0) {
                    swap(list, i, j);
                    i++;
                }
            }
            swap(list, i, high);

            quickSort(list, low, i - 1, comparator);
            quickSort(list, i + 1, high, comparator);
        }
    }
}
