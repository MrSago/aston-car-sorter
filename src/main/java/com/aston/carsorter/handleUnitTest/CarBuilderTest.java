package com.aston.carsorter.handleUnitTest;

import com.aston.carsorter.exception.ValidationException;
import com.aston.carsorter.model.Car;

public class CarBuilderTest {

    public static void run() {
        happyPath();
        powerInvalid();
        modelEmpty();
        modelContainsSeparator();
        yearTooOld();
        yearInFuture();
        System.out.println("  ✔ CarBuilderTest");
    }

    private static void happyPath() {
        Car car = Car.builder()
                .power(150)
                .model("Toyota")
                .year(2020)
                .build();

        Assert.assertEquals(150, car.getField(1));
        Assert.assertEquals("Toyota", car.getField(2));
        Assert.assertEquals(2020, car.getField(3));
    }

    private static void powerInvalid() {
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(0).model("M").year(2020).build());
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(-5).model("M").year(2020).build());
    }

    private static void modelEmpty() {
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model(null).year(2020).build());
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("").year(2020).build());
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("   ").year(2020).build());
    }

    private static void modelContainsSeparator() {
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("To;yota").year(2020).build());
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("To\nyota").year(2020).build());
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("To\ryota").year(2020).build());
    }

    private static void yearTooOld() {
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("M").year(1885).build());
    }

    private static void yearInFuture() {
        int future = java.time.Year.now().getValue() + 1;
        Assert.assertThrows(ValidationException.class, () ->
                Car.builder().power(100).model("M").year(future).build());
    }
}