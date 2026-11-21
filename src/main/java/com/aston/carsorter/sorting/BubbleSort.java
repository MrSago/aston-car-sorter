package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;

public class BubbleSort<T> extends AbstractSort<T>{

    @Override
    protected void customSort(CustomList<T> list, Comparator<? super T> comparator) {
        for (int i = 0; i < list.size() - 1; i++) {
            boolean end = true;
            for (int j = 0; j < list.size() - i - 1; j++) {
                if (comparator.compare(list.get(j), list.get(j + 1)) > 0) {
                    swap(list, j, j+1);
                    end = false;
                }
            }
            if (end) return;
        }
    }
}
