package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;

import java.util.Comparator;
import java.util.Objects;

public class Sorter<T> {
    private SortStrategy<T> sortStrategy;
    private final Comparator<? super T> defaultComparator;

    public Sorter(SortStrategy<T> sortStrategy, Comparator<? super T> defaultComparator) {
        setSortStrategy(sortStrategy);
        this.defaultComparator = defaultComparator;
    }

    public static <T extends Comparable<? super T>> Sorter<T> defaultSorter(SortStrategy<T> sortStrategy){
        return new Sorter<>(sortStrategy, Comparator.naturalOrder());
    }

    public SortStrategy<T> getSortStrategy() {
        return sortStrategy;
    }

    public void setSortStrategy(SortStrategy<T> sortStrategy) {
        this.sortStrategy = Objects.requireNonNull(sortStrategy, "Стратегия сортировки не может быть пустой");
    }

    public void sort(CustomList<T> list, Comparator<? super T> comparator){
        sortStrategy.sort(list, comparator);
    }

    public void sort(CustomList<T> list){
        sortStrategy.sort(list, defaultComparator);
    }
}
