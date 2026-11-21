package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;

public class InsertionSort<T> extends AbstractSort<T> {

    @Override
    protected void customSort(CustomList<T> list, Comparator<? super T> comparator) {
        for (int i = 1; i < list.size(); i++) {
            T key = list.get(i);
            int j = i - 1;

            while (j >= 0 && comparator.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }

            list.set(j + 1, key);
        }
    }

}
