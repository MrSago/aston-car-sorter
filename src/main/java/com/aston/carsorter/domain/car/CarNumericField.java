package com.aston.carsorter.domain.car;

import com.aston.carsorter.domain.field.NumericField;
import java.util.function.ToIntFunction;

public enum CarNumericField implements NumericField<Car> {
    POWER(Car::power),
    YEAR(Car::year);

    private final ToIntFunction<Car> key;

    CarNumericField(ToIntFunction<Car> key) {
        this.key = key;
    }

    @Override
    public ToIntFunction<Car> key() {
        return key;
    }
}
