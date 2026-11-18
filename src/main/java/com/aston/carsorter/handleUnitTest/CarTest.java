package com.aston.carsorter.handleUnitTest;

import com.aston.carsorter.model.Car;

public class CarTest {

    public static void run() {
        getFieldByIndex();
        getFieldWrongIndex();
        getNumericField();
        getNumericFieldForStringThrows();
        equalsAndHashCode();
        toStringFormat();
        fieldsCount();
        System.out.println("  ✔ CarTest");
    }

    private static Car sample() {
        return Car.builder().power(150).model("Toyota").year(2020).build();
    }

    private static void getFieldByIndex() {
        Car c = sample();
        // FIELD_POWER = 1, FIELD_MODEL = 2, FIELD_YEAR = 3
        Assert.assertEquals(150, c.getField(1));
        Assert.assertEquals("Toyota", c.getField(2));
        Assert.assertEquals(2020, c.getField(3));
    }

    private static void getFieldWrongIndex() {
        Assert.assertThrows(IllegalArgumentException.class, () -> sample().getField(99));
        Assert.assertThrows(IllegalArgumentException.class, () -> sample().getField(0));
    }

    private static void getNumericField() {
        Car c = sample();
        Assert.assertEquals(150, c.getNumericField(1));   // power
        Assert.assertEquals(2020, c.getNumericField(3));  // year
    }

    private static void getNumericFieldForStringThrows() {
        Assert.assertThrows(UnsupportedOperationException.class,
                () -> sample().getNumericField(2));       // model
    }

    private static void equalsAndHashCode() {
        Car a = sample();
        Car b = sample();
        Car c = Car.builder().power(151).model("Toyota").year(2020).build();

        Assert.assertEquals(a, b);
        Assert.assertEquals(a.hashCode(), b.hashCode());
        Assert.assertNotEquals(a, c);
    }

    private static void toStringFormat() {
        Assert.assertEquals("150;Toyota;2020", sample().toString());
    }

    private static void fieldsCount() {
        Assert.assertEquals(3, sample().getFieldsCount());
    }
}