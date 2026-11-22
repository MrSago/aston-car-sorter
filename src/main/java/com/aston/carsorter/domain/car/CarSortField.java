package com.aston.carsorter.domain.car;

import com.aston.carsorter.domain.field.SortField;
import java.util.Comparator;

public enum CarSortField implements SortField<Car> {
    ALL(Comparator.naturalOrder()),
    MODEL(Comparator.comparing(Car::model));

    private final Comparator<Car> comparator;

    CarSortField(Comparator<Car> comparator) {
        this.comparator = comparator;
    }

    @Override
    public Comparator<Car> comparator() {
        return comparator;
    }
}
