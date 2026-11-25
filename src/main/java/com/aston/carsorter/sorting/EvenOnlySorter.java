package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.ToLongFunction;

public final class EvenOnlySorter<T> implements Sorter<T> {
    private final Sorter<T> delegate;
    private final ToLongFunction<? super T> keyExtractor;

    public EvenOnlySorter(Sorter<T> delegate, ToLongFunction<? super T> keyExtractor) {
        this.delegate = Objects.requireNonNull(delegate, "Делегат не может быть null");
        this.keyExtractor = Objects.requireNonNull(keyExtractor, "Функция ключа не может быть null");
    }

    @Override
    public void sort(List<T> items, Comparator<? super T> order) {
        if (SortingUtils.isInvalidOrSorted(items, order)) {
            return;
        }

        int[] evenIndices = new int[items.size()];
        List<T> evenElements = new CustomList<>();
        int count = 0;

        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            if (keyExtractor.applyAsLong(item) % 2 == 0) {
                evenIndices[count++] = i;
                evenElements.add(item);
            }
        }

        if (count > 1) {
            delegate.sort(evenElements, order);
            for (int i = 0; i < count; i++) {
                items.set(evenIndices[i], evenElements.get(i));
            }
        }
    }

    public void sortByKey(List<T> items) {
        sort(items, Comparator.comparingLong(keyExtractor));
    }
}
