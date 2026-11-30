package com.aston.carsorter.domain.garage;

import com.aston.carsorter.domain.field.NumericField;
import java.util.function.ToIntFunction;

public enum GarageNumericField implements NumericField<Garage> {
    AREA(Garage::area),
    CAPACITY(Garage::capacity);

    private final ToIntFunction<Garage> key;

    GarageNumericField(ToIntFunction<Garage> key) {
        this.key = key;
    }

    @Override
    public ToIntFunction<Garage> key() {
        return key;
    }
}
