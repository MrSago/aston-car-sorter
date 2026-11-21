package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;
import java.util.Objects;

abstract class AbstractSort<T> implements SortStrategy<T> {
    @Override
    public final void sort(CustomList<T> list, Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "Компаратор не может быть пустым");
        if (isNotSortable(list)) return;

        customSort(list, comparator);
    }

    protected final void swap(CustomList<T> list, int i, int j){
        T temp = list.set(i, list.get(j));
        list.set(j, temp);
    }


    protected abstract void  customSort(CustomList<T> list, Comparator<? super T> comparator);
}
