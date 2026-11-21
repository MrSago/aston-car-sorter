package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

public class EvenOddSorter<T> extends Sorter<T>{
    private final Function<T, ? extends Number> function;

    public EvenOddSorter(SortStrategy<T> sortStrategy, Function<T, ? extends Number> function) {
        Objects.requireNonNull(function, "Функция не может быть пустой");
        this.function = function;
        super(sortStrategy, Comparator.comparingLong( item -> function.apply(item).longValue()));
    }

    @Override
    public void sort(CustomList<T> list, Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "Компаратор не может быть пустым");
        evenOddSort(list, evenElements -> super.sort(evenElements, comparator));
    }

    @Override
    public void sort(CustomList<T> list) {
        evenOddSort(list, super::sort);
    }

    private void evenOddSort(CustomList<T> list,  Consumer<CustomList<T>> sortAction){
        if  (super.getSortStrategy().isNotSortable(list)) return;
        int[] evenIndices = new int[list.size()];
        CustomList<T> evenElements = new CustomList<>();
        int count = 0;

        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (function.apply(item).longValue() % 2 == 0) {
                evenIndices[count++] = i;
                evenElements.add(item);
            }
        }

        if (count > 1) {
            sortAction.accept(evenElements);
            for (int i = 0; i < count; i++) {
                list.set(evenIndices[i], evenElements.get(i));
            }
        }
    }
}
