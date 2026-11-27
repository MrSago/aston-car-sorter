package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;

public final class InsertionSorter<T> implements Sorter<T> {

    @Override
    public void sort(List<T> items, Comparator<? super T> order) {
        if (SortingUtils.isInvalidOrSorted(items, order)) {
            return;
        }

        for (int i = 1; i < items.size(); i++) {
            T key = items.get(i);
            int j = i - 1;

            while (j >= 0 && order.compare(items.get(j), key) > 0) {
                items.set(j + 1, items.get(j));
                j--;
            }
            items.set(j + 1, key);
        }
    }
}
