package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;

public final class BubbleSorter<T> implements Sorter<T> {

    @Override
    public void sort(List<T> items, Comparator<? super T> order) {
        if (SortingUtils.isInvalidOrSorted(items, order)) {
            return;
        }

        int n = items.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (order.compare(items.get(j), items.get(j + 1)) > 0) {
                    SortingUtils.swap(items, j, j + 1);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }
}
