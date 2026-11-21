package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;

public class QuickSort<T> extends AbstractSort<T>{

    @Override
    protected void customSort(CustomList<T> list, Comparator<? super T> comparator) {
        quickSort(list, 0, list.size() - 1, comparator);
    }

    private void quickSort(CustomList<T> list, int low, int high, Comparator<? super T> comparator){
        if (low < high){
            T pivot = list.get(high);
            int i = low;

            for (int j = low; j < high; j++){
                if (comparator.compare(list.get(j), pivot) <= 0){
                    swap(list, i, j);
                    i++;
                }
            }
            swap(list,i,high);

            quickSort(list, low, i - 1, comparator);
            quickSort(list, i + 1, high, comparator);
        }
    }
}
