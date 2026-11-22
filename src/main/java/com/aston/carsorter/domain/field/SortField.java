package com.aston.carsorter.domain.field;

import java.util.Comparator;

public interface SortField<T> {

    Comparator<T> comparator();
}
