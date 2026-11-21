package com.aston.carsorter.sorting;

import java.util.function.Supplier;

public enum SortAlgorithm {
    BUBBLE("Пузырьковая сортировка", BubbleSort::new),
    QUICK("Быстрая сортировка", QuickSort::new),
    INSERTION("Сортировка вставками", InsertionSort::new);

    private final String title;
    private final Supplier<SortStrategy<?>> factory;

    SortAlgorithm(String title, Supplier<SortStrategy<?>> factory) {
        this.title = title;
        this.factory = factory;
    }

    public String getTitle() {
        return title;
    }

    @SuppressWarnings("unchecked")
    public <T> SortStrategy<T> createStrategy() {
        return (SortStrategy<T>) factory.get();
    }
}

