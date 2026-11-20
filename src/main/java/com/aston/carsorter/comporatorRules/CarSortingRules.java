package com.aston.carsorter.comporatorRules;

import java.util.Comparator;

import com.aston.carsorter.model.Car;

public final class CarSortingRules {
    public static final int FIELD_POWER = Car.FIELD_POWER;
    public static final int FIELD_MODEL = Car.FIELD_MODEL;
    public static final int FIELD_YEAR = Car.FIELD_YEAR;
	
	private CarSortingRules() {
        // Утилитарный класс
    }
	
	public static final Comparator<Car> BY_POWER = Comparator.comparingInt(Car::getPower);
	public static final Comparator<Car> BY_MODEL = Comparator.comparing(Car::getModel);
	public static final Comparator<Car> BY_YEAR = Comparator.comparingInt(Car::getYear);
}
