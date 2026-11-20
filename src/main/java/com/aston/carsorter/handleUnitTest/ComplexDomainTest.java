package com.aston.carsorter.handleUnitTest;

import java.util.ArrayList;
import java.util.List;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.comporatorRules.CarSortingRules;
import com.aston.carsorter.contract.EvenOddSortable;
import com.aston.carsorter.exception.ValidationException;
import com.aston.carsorter.model.Car;
import com.aston.carsorter.model.CarBuilder;

/**
 * Комплексный тест доменной зоны (Car + Builder + Validator + EvenOddSortable).
 *
 * Запуск: java handleUnitTest.ComplexDomainTest
 *
 * Печатает прогресс по каждому блоку, считает passed/failed,
 * в конце — сводку и код выхода (0 — всё ок, 1 — есть падения).
 */
public final class ComplexDomainTest {

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    private ComplexDomainTest() {
    }

    public static void run() {
        long start = System.currentTimeMillis();

        printHeader();

        runBlock("Builder: happy path", ComplexDomainTest::builderHappyPath);
        runBlock("Builder: невалидная мощность", ComplexDomainTest::builderInvalidPower);
        runBlock("Builder: невалидная модель", ComplexDomainTest::builderInvalidModel);
        runBlock("Builder: невалидный год", ComplexDomainTest::builderInvalidYear);

        runBlock("Car: геттеры", ComplexDomainTest::carGetters);
        runBlock("Car: equals/hashCode", ComplexDomainTest::carEqualsHashCode);
        runBlock("Car: toString (CSV-формат)", ComplexDomainTest::carToString);

        runBlock("SortableEntity: getField по индексам", ComplexDomainTest::getFieldByIndex);
        runBlock("SortableEntity: getField неверный индекс", ComplexDomainTest::getFieldWrongIndex);
        runBlock("SortableEntity: getFieldsCount", ComplexDomainTest::getFieldsCount);

        runBlock("EvenOddSortable: getNumericField (power/year)", ComplexDomainTest::getNumericFieldOk);
        runBlock("EvenOddSortable: getNumericField (model) -> UnsupportedOperationException",
                ComplexDomainTest::getNumericFieldModelThrows);
        runBlock("EvenOddSortable: getNumericField неверный индекс",
                ComplexDomainTest::getNumericFieldWrongIndex);

        runBlock("EvenOddSortable: isEvenField (чётные/нечётные)", ComplexDomainTest::isEvenField);
        runBlock("EvenOddSortable: isEvenField на model -> падает",
                ComplexDomainTest::isEvenFieldOnModelThrows);

        runBlock("EvenOddSortable: контракт через интерфейс", ComplexDomainTest::contractThroughInterface);

        long elapsed = System.currentTimeMillis() - start;
        printSummary(elapsed);

        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------------------------------------------------------------- runner

    private static void printHeader() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║        КОМПЛЕКСНЫЙ ТЕСТ ДОМЕНА (Car / Builder / Validator) ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void runBlock(String name, Runnable test) {
        System.out.printf("▶ %-60s", name);
        try {
            test.run();
            passed++;
            System.out.println(" [ OK ]");
        } catch (AssertionError e) {
            failed++;
            failures.add(name + " -> " + e.getMessage());
            System.out.println(" [FAIL]");
            System.out.println("      " + e.getMessage());
        } catch (Throwable t) {
            failed++;
            failures.add(name + " -> " + t.getClass().getSimpleName() + ": " + t.getMessage());
            System.out.println(" [ERR ]");
            System.out.println("      " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
    }

    private static void printSummary(long elapsedMs) {
        int total = passed + failed;
        System.out.println();
        System.out.println("──────────────────────────────────────────────────────────");
        System.out.printf("Всего блоков: %d | passed: %d | failed: %d | время: %d ms%n",
                total, passed, failed, elapsedMs);
        if (failed == 0) {
            System.out.println("Результат: ВСЁ ЗЕЛЁНОЕ ✔");
        } else {
            System.out.println("Результат: ЕСТЬ ПАДЕНИЯ ✘");
            System.out.println("Список падений:");
            for (String f : failures) {
                System.out.println("  • " + f);
            }
        }
        System.out.println("──────────────────────────────────────────────────────────");
    }

    // ---------------------------------------------------------------- blocks

    private static void builderHappyPath() {
        Car car = Car.builder()
                .power(150)
                .model("Toyota")
                .year(2020)
                .build();

        assertEq(150, car.getPower(), "power");
        assertEq("Toyota", car.getModel(), "model");
        assertEq(2020, car.getYear(), "year");
    }

    private static void builderInvalidPower() {
        assertThrows(ValidationException.class,
                () -> Car.builder().power(0).model("M").year(2020).build(),
                "power=0");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(-5).model("M").year(2020).build(),
                "power=-5");
    }

    private static void builderInvalidModel() {
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model(null).year(2020).build(),
                "model=null");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("").year(2020).build(),
                "model=''");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("   ").year(2020).build(),
                "model='   '");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("To;yota").year(2020).build(),
                "model содержит ';'");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("To\nyota").year(2020).build(),
                "model содержит '\\n'");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("To\ryota").year(2020).build(),
                "model содержит '\\r'");
    }

    private static void builderInvalidYear() {
        int future = java.time.Year.now().getValue() + 1;
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("M").year(1885).build(),
                "year=1885");
        assertThrows(ValidationException.class,
                () -> Car.builder().power(100).model("M").year(future).build(),
                "year=future");
    }

    private static void carGetters() {
        Car c = sample();
        assertEq(150, c.getPower(), "getPower");
        assertEq("Toyota", c.getModel(), "getModel");
        assertEq(2020, c.getYear(), "getYear");
    }

    private static void carEqualsHashCode() {
        Car a = sample();
        Car b = sample();
        Car c = Car.builder().power(151).model("Toyota").year(2020).build();

        assertTrue(a.equals(b), "a.equals(b)");
        assertEq(a.hashCode(), b.hashCode(), "hashCode a==b");
        assertFalse(a.equals(c), "a.equals(c) должно быть false");
        assertFalse(a.equals(null), "a.equals(null) должно быть false");
        assertFalse(a.equals("not a car"), "a.equals(String) должно быть false");
    }

    private static void carToString() {
        assertEq("150;Toyota;2020", sample().toString(), "toString CSV");
    }

    private static void getFieldByIndex() {
        Car c = sample();
        assertEq(150, c.getField(Car.FIELD_POWER), "getField(POWER)");
        assertEq("Toyota", c.getField(Car.FIELD_MODEL), "getField(MODEL)");
        assertEq(2020, c.getField(Car.FIELD_YEAR), "getField(YEAR)");
    }

    private static void getFieldWrongIndex() {
        Car c = sample();
        assertThrows(IllegalArgumentException.class,
                () -> c.getField(0), "getField(0)");
        assertThrows(IllegalArgumentException.class,
                () -> c.getField(99), "getField(99)");
    }

    private static void getFieldsCount() {
        assertEq(3, sample().getFieldsCount(), "getFieldsCount");
    }

    private static void getNumericFieldOk() {
        Car c = sample();
        assertEq(150, c.getNumericField(Car.FIELD_POWER), "getNumericField(POWER)");
        assertEq(2020, c.getNumericField(Car.FIELD_YEAR), "getNumericField(YEAR)");
    }

    private static void getNumericFieldModelThrows() {
        Car c = sample();
        assertThrows(UnsupportedOperationException.class,
                () -> c.getNumericField(Car.FIELD_MODEL),
                "getNumericField(MODEL)");
    }

    private static void getNumericFieldWrongIndex() {
        Car c = sample();
        assertThrows(IllegalArgumentException.class,
                () -> c.getNumericField(0), "getNumericField(0)");
        assertThrows(IllegalArgumentException.class,
                () -> c.getNumericField(99), "getNumericField(99)");
    }

    private static void isEvenField() {
        Car evenPower = Car.builder().power(100).model("A").year(2020).build();
        Car oddPower = Car.builder().power(101).model("B").year(2021).build();

        assertTrue(evenPower.isEvenField(Car.FIELD_POWER), "100 -> чётное");
        assertFalse(oddPower.isEvenField(Car.FIELD_POWER), "101 -> нечётное");

        assertTrue(evenPower.isEvenField(Car.FIELD_YEAR), "2020 -> чётное");
        assertFalse(oddPower.isEvenField(Car.FIELD_YEAR), "2021 -> нечётное");
    }

    private static void isEvenFieldOnModelThrows() {
        Car c = sample();
        assertThrows(UnsupportedOperationException.class,
                () -> c.isEvenField(Car.FIELD_MODEL),
                "isEvenField(MODEL) должен падать через getNumericField");
    }

    private static void contractThroughInterface() {
        EvenOddSortable entity = sample();
        assertEq(150, entity.getNumericField(Car.FIELD_POWER), "через EvenOddSortable: numeric POWER");
        assertTrue(entity.isEvenField(Car.FIELD_POWER), "через EvenOddSortable: isEvenField(POWER)");
        assertEq(3, entity.getFieldsCount(), "через EvenOddSortable: getFieldsCount");
        assertEq("Toyota", entity.getField(Car.FIELD_MODEL), "через EvenOddSortable: getField(MODEL)");
    }

    // ---------------------------------------------------------------- helpers

    private static Car sample() {
        return Car.builder().power(150).model("Toyota").year(2020).build();
    }

    private static void assertEq(Object expected, Object actual, String what) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(what + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void assertTrue(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError(what + ": expected true, got false");
        }
    }

    private static void assertFalse(boolean condition, String what) {
        if (condition) {
            throw new AssertionError(what + ": expected false, got true");
        }
    }

    private static <T extends Throwable> void assertThrows(
            Class<T> expectedType, Runnable action, String what) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(what + ": expected " + expectedType.getSimpleName()
                    + ", but got " + t.getClass().getSimpleName() + ": " + t.getMessage(), t);
        }
        throw new AssertionError(what + ": expected " + expectedType.getSimpleName()
                + ", but nothing thrown");
    }
}