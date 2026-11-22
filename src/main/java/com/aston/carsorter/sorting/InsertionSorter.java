package com.aston.carsorter.sorting;

import java.util.Comparator;
import java.util.List;

public class InsertionSorter<T> implements Sorter<T> {

    @Override
    public void sort(List<T> list, Comparator<? super T> order) {
        for (int i = 1; i < list.size(); i++) {
            T key = list.get(i);
            int j = i - 1;

            while (j >= 0 && order.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }

            list.set(j + 1, key);
        }
    }
}
