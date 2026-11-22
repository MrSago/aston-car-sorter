package com.aston.carsorter.model.car;

import java.util.Comparator;

import com.aston.validators.CarValidator;

public record Car(String model, int power, int year) implements Comparable<Car> {
    
    private static final Comparator<Car> NATURAL_ORDER = Comparator
            .comparing(Car::model)
            .thenComparingInt(Car::power)
            .thenComparingInt(Car::year);

    public Car {
        CarValidator.validate(model, power, year);
    }

    @Override
    public int compareTo(Car other) {
        return NATURAL_ORDER.compare(this, other);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String model;
        private int power;
        private int year;

        private Builder() { }

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder power(int power) {
            this.power = power;
            return this;
        }

        public Builder year(int year) {
            this.year = year;
            return this;
        }

        public Car build() {
            return new Car(model, power, year);
        }
    }
}