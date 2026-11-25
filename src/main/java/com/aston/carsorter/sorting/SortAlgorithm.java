package com.aston.carsorter.sorting;

public enum SortAlgorithm {
    BUBBLE(BubbleSorter::new),
    QUICK(QuickSorter::new),
    INSERTION(InsertionSorter::new);

    @FunctionalInterface
    private interface SorterFactory {
        <T> Sorter<T> create();
    }

    private final SorterFactory factory;

    SortAlgorithm(SorterFactory factory) {
        this.factory = factory;
    }

    public <T> Sorter<T> sorter() {
        return factory.create();
    }
}
