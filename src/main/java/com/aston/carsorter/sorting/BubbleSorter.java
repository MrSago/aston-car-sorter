package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;

public class BubbleSorter<T> implements Sorter<T> {

    @Override
    public void sort(List<T> items, Comparator<? super T> order) {
        for (int end = items.size() - 1; end > 0; end--) {
            boolean swapped = false;
            for (int i = 0; i < end; i++) {
                T current = items.get(i);
                T next = items.get(i + 1);
                if (order.compare(current, next) > 0) {
                    items.set(i, next);
                    items.set(i + 1, current);
                    swapped = true;
                }
            }
            if (!swapped) {
                return;
            }
        }
    }
}
