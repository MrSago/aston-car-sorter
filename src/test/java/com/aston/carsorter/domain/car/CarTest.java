package com.aston.carsorter.domain.car;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.domain.ValidationException;
import org.junit.jupiter.api.Test;

class CarTest {

    private static Car car(String model, int power, int year) {
        return Car.builder().model(model).power(power).year(year).build();
    }

    @Test
    void buildsValidCar() {
        Car car = car("Toyota Camry", 181, 2021);

        assertEquals(new Car("Toyota Camry", 181, 2021), car);
    }

    @Test
    void rejectsInvalidValuesWithFieldName() {
        assertEquals(
                "model",
                assertThrows(ValidationException.class, () -> car(" ", 100, 2000))
                        .field());
        assertEquals(
                "model",
                assertThrows(ValidationException.class, () -> car(null, 100, 2000))
                        .field());
        assertEquals(
                "power",
                assertThrows(ValidationException.class, () -> car("A", 0, 2000)).field());
        assertEquals(
                "year",
                assertThrows(ValidationException.class, () -> car("A", 100, 1800))
                        .field());
    }

    @Test
    void rejectsInvalidValuesEvenWithoutBuilder() {
        assertThrows(ValidationException.class, () -> new Car("A", 100, 3000));
    }

    @Test
    void ordersNaturallyByModelPowerAndYear() {
        assertTrue(car("Audi", 300, 2020).compareTo(car("BMW", 100, 2000)) < 0);
        assertTrue(car("BMW", 100, 2020).compareTo(car("BMW", 200, 2000)) < 0);
        assertTrue(car("BMW", 100, 2000).compareTo(car("BMW", 100, 2020)) < 0);
        assertEquals(0, car("BMW", 100, 2000).compareTo(car("BMW", 100, 2000)));
    }

    @Test
    void fieldsCompareBySingleValue() {
        Car slowNew = car("Audi", 100, 2020);
        Car fastOld = car("Audi", 300, 2000);

        assertTrue(CarNumericField.POWER.comparator().compare(slowNew, fastOld) < 0);
        assertTrue(CarNumericField.YEAR.comparator().compare(slowNew, fastOld) > 0);
        assertEquals(0, CarSortField.MODEL.comparator().compare(slowNew, fastOld));
        assertEquals(300, CarNumericField.POWER.key().applyAsInt(fastOld));
    }
}
