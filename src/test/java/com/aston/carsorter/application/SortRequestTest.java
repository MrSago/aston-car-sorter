package com.aston.carsorter.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.util.List;
import org.junit.jupiter.api.Test;

class SortRequestTest {

    @Test
    void acceptsEveryExistingAlgorithmWithNumericCarField() {
        for (SortAlgorithm algorithm : SortAlgorithm.values()) {
            SortRequest<Car> request =
                    new SortRequest<>(CarNumericField.POWER, SortDirection.DESCENDING, algorithm, true);
            assertSame(CarNumericField.POWER, request.field());
            assertSame(SortDirection.DESCENDING, request.direction());
            assertSame(algorithm, request.algorithm());
            assertTrue(request.evenOnly());
        }
    }

    @Test
    void allowsNonNumericCarFieldWhenEvenOnlyIsFalse() {
        SortRequest<Car> request =
                new SortRequest<>(CarSortField.MODEL, SortDirection.ASCENDING, SortAlgorithm.BUBBLE, false);
        assertFalse(request.evenOnly());
    }

    @Test
    void rejectsNullReferenceComponentsByName() {
        assertEquals(
                "field",
                assertThrows(
                                NullPointerException.class,
                                () -> new SortRequest<Car>(
                                        null, SortDirection.ASCENDING, SortAlgorithm.BUBBLE, false))
                        .getMessage());
        assertEquals(
                "direction",
                assertThrows(
                                NullPointerException.class,
                                () -> new SortRequest<>(
                                        CarSortField.MODEL, null, SortAlgorithm.BUBBLE, false))
                        .getMessage());
        assertEquals(
                "algorithm",
                assertThrows(
                                NullPointerException.class,
                                () -> new SortRequest<>(
                                        CarSortField.MODEL, SortDirection.ASCENDING, null, false))
                        .getMessage());
    }

    @Test
    void rejectsEvenOnlyForNonNumericCarFieldsWithExactMessage() {
        for (SortField<Car> field : List.<SortField<Car>>of(CarSortField.ALL, CarSortField.MODEL)) {
            assertEquals(
                    "Чётная сортировка доступна только для числового поля: " + field,
                    assertThrows(
                                    IllegalArgumentException.class,
                                    () -> new SortRequest<>(
                                            field, SortDirection.ASCENDING, SortAlgorithm.QUICK, true))
                            .getMessage());
        }
    }
}
