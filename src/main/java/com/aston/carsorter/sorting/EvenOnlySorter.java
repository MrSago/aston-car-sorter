package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.ToIntFunction;

public final class EvenOnlySorter<T> implements Sorter<T> {

    private final Sorter<T> delegate;
    private final ToIntFunction<? super T> key;

    public EvenOnlySorter(Sorter<T> delegate, ToIntFunction<? super T> key) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.key = Objects.requireNonNull(key, "key");
    }

    @Override
    public void sort(List<T> list, Comparator<? super T> order) {
        int[] evenIndices = new int[list.size()];
        List<T> evenElements = new CustomList<>();

        for (int i = 0; i < list.size(); i++) {
            T item = list.get(i);
            if (key.applyAsInt(item) % 2 == 0) {
                evenIndices[evenElements.size()] = i;
                evenElements.add(item);
            }
        }

        delegate.sort(evenElements, order);
        for (int i = 0; i < evenElements.size(); i++) {
            list.set(evenIndices[i], evenElements.get(i));
        }
    }
}
