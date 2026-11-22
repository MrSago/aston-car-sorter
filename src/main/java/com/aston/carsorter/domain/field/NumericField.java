package com.aston.carsorter.domain.field;

import java.util.Comparator;
import java.util.function.ToIntFunction;

public interface NumericField<T> extends SortField<T> {

    ToIntFunction<T> key();

    @Override
    default Comparator<T> comparator() {
        return Comparator.comparingInt(key());
    }
}
