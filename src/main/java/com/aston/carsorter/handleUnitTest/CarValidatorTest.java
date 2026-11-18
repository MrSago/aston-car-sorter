package com.aston.carsorter.handleUnitTest;

import com.aston.carsorter.exception.ValidationException;
import com.aston.carsorter.validators.CarValidator;

public class CarValidatorTest {

    public static void run() {
        validDataDoesNotThrow();
        powerInvalid();
        modelNull();
        modelEmpty();
        modelWhitespace();
        modelContainsSeparator();
        modelContainsNewline();
        yearBelowMin();
        yearAboveCurrent();
        yearBoundaries();
        System.out.println("  ✔ CarValidatorTest");
    }

    private static void validDataDoesNotThrow() {
        CarValidator.validate(100, "Toyota", 2020);
        CarValidator.validate(1, "A", 1886);
    }

    private static void powerInvalid() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(0, "M", 2020));
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(-1, "M", 2020));
    }

    private static void modelNull() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, null, 2020));
    }

    private static void modelEmpty() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "", 2020));
    }

    private static void modelWhitespace() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "   ", 2020));
    }

    private static void modelContainsSeparator() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "Toy;ota", 2020));
    }

    private static void modelContainsNewline() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "Toy\nota", 2020));
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "Toy\rota", 2020));
    }

    private static void yearBelowMin() {
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "M", 1885));
    }

    private static void yearAboveCurrent() {
        int future = java.time.Year.now().getValue() + 1;
        Assert.assertThrows(ValidationException.class,
                () -> CarValidator.validate(100, "M", future));
    }

    private static void yearBoundaries() {
        // 1886 — валиден, текущий год — валиден
        CarValidator.validate(100, "M", 1886);
        CarValidator.validate(100, "M", java.time.Year.now().getValue());
    }
}