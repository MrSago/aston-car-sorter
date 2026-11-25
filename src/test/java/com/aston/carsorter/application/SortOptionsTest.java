package com.aston.carsorter.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.field.SortField;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SortOptionsTest {

    @Test
    void preservesFieldOrderAndDefaultField() {
        SortOptions<Car> options = new SortOptions<>(
                List.of(CarNumericField.YEAR, CarSortField.MODEL, CarNumericField.POWER),
                CarSortField.MODEL);

        assertEquals(
                List.of(CarNumericField.YEAR, CarSortField.MODEL, CarNumericField.POWER),
                options.fields());
        assertSame(CarSortField.MODEL, options.defaultField());
    }

    @Test
    void makesDefensiveUnmodifiableCopy() {
        List<SortField<Car>> input = new ArrayList<>(List.of(CarSortField.ALL, CarNumericField.POWER));
        SortOptions<Car> options = new SortOptions<>(input, CarSortField.ALL);
        input.clear();

        assertEquals(List.of(CarSortField.ALL, CarNumericField.POWER), options.fields());
        assertThrows(UnsupportedOperationException.class, () -> options.fields().add(CarNumericField.YEAR));
    }

    @Test
    void rejectsNullReferenceComponentsByName() {
        assertEquals(
                "fields",
                assertThrows(
                                NullPointerException.class,
                                () -> new SortOptions<Car>(null, CarSortField.ALL))
                        .getMessage());
        assertEquals(
                "defaultField",
                assertThrows(
                                NullPointerException.class,
                                () -> new SortOptions<>(List.<SortField<Car>>of(CarSortField.ALL), null))
                        .getMessage());
    }

    @Test
    void rejectsDefaultFieldAbsentFromListWithExactMessage() {
        assertEquals(
                "Поле по умолчанию отсутствует в списке: POWER",
                assertThrows(
                                IllegalArgumentException.class,
                                () -> new SortOptions<>(
                                        List.<SortField<Car>>of(CarSortField.ALL, CarSortField.MODEL),
                                        CarNumericField.POWER))
                        .getMessage());
    }
}
