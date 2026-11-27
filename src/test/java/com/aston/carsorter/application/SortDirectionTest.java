package com.aston.carsorter.application;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import java.util.Comparator;
import org.junit.jupiter.api.Test;

class SortDirectionTest {

    @Test
    void ascendingReturnsOriginalComparator() {
        Comparator<Car> order = CarNumericField.POWER.comparator();
        assertSame(order, SortDirection.ASCENDING.apply(order));
    }

    @Test
    void descendingReversesRealCarFieldComparator() {
        Car weaker = new Car("Audi", 100, 2010);
        Car stronger = new Car("BMW", 200, 2020);
        Comparator<Car> order = CarNumericField.POWER.comparator();

        assertTrue(order.compare(weaker, stronger) < 0);
        assertTrue(SortDirection.DESCENDING.apply(order).compare(weaker, stronger) > 0);
    }
}
