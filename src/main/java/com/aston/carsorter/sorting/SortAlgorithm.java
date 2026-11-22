package com.aston.carsorter.sorting;

public enum SortAlgorithm {
    BUBBLE,
    QUICK,
    INSERTION;

    public <T> Sorter<T> sorter() {
        return switch (this) {
            case BUBBLE -> new BubbleSorter<>();
            case QUICK -> new QuickSorter<>();
            case INSERTION -> new InsertionSorter<>();
        };
    }
}
