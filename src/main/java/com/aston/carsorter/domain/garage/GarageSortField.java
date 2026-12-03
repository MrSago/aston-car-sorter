package com.aston.carsorter.domain.garage;

import com.aston.carsorter.domain.field.SortField;
import java.util.Comparator;

public enum GarageSortField implements SortField<Garage> {
    ALL(Comparator.naturalOrder()),
    ADDRESS(Comparator.comparing(Garage::address));

    private final Comparator<Garage> comparator;

    GarageSortField(Comparator<Garage> comparator) {
        this.comparator = comparator;
    }

    @Override
    public Comparator<Garage> comparator() {
        return comparator;
    }
}
