package com.aston.carsorter.model;

import com.aston.carsorter.validators.CarValidator;

public class CarBuilder {
	private int power;
    private String model;
    private int year;

    public CarBuilder power(int power) {
        this.power = power;
        return this;
    }

    public CarBuilder model(String model) {
        this.model = model;
        return this;
    }

    public CarBuilder year(int year) {
        this.year = year;
        return this;
    }

    public Car build() {
        // Валидация вызывается строго перед созданием
        CarValidator.validate(power, model, year);
        // Они в одном пакете, поэтому и видны
        return new Car(power, model, year);
    }
}
