package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;

public final class QuickSorter<T> implements Sorter<T> {

    @Override
    public void sort(List<T> items, Comparator<? super T> order) {
        if (SortingUtils.isInvalidOrSorted(items, order)) {
            return;
        }
        quickSort(items, 0, items.size() - 1, order);
    }

    private void quickSort(List<T> items, int low, int high, Comparator<? super T> order) {
        if (low < high) {
            int mid = low + (high - low) / 2;
            SortingUtils.swap(items, mid, high);

            T pivot = items.get(high);
            int i = low;

            for (int j = low; j < high; j++) {
                if (order.compare(items.get(j), pivot) <= 0) {
                    SortingUtils.swap(items, i, j);
                    i++;
                }
            }
            SortingUtils.swap(items, i, high);

            quickSort(items, low, i - 1, order);
            quickSort(items, i + 1, high, order);
        }
    }
}
