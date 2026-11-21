package com.aston.carsorter.model;

import java.util.Comparator;
import java.util.Objects;

import com.aston.carsorter.comporatorRules.CarSortingRules;
import com.aston.carsorter.contract.EvenOddSortable;

public final class Car implements Comparable<Car>, EvenOddSortable {
	public static final int FIELD_POWER = 1;
	public static final int FIELD_MODEL = 2;
	public static final int FIELD_YEAR = 3;

	private final int power;
	private final String model;
	private final int year;

	private static final int COUNT_FIELD = 3;

    private static final Comparator<Car> DEFAULT_COMPARATOR = Comparator.comparing(Car::getModel)
        .thenComparingInt(Car::getPower)
        .thenComparingInt(Car::getYear);

	// default - чтоб было видно только в одном пакете.
	Car(int power, String model, int year) {
		this.power = power;
		this.model = model;
		this.year = year;
	}

	// Фабричный метод для красивого взаимодействия (возвращает вынесенный билдер). Не сказать что это API, просто чтоб было красиво
	public static CarBuilder builder() {
		return new CarBuilder();
	}

	public int getPower() {
		return this.power;
	}

	public String getModel() {
		return this.model;
	}

	public int getYear() {
		return this.year;
	}

	@Override
	public Object getField(int fieldIndex) {
		return switch (fieldIndex) {
			case FIELD_POWER -> power;
			case FIELD_MODEL -> model;
			case FIELD_YEAR -> year;
			default -> throw new IllegalArgumentException("Неверный индекс поля: " + fieldIndex);
		};
	}

	@Override
	public int getFieldsCount() {
		return COUNT_FIELD;
	}

	@Override
	public int getNumericField(int fieldIndex) {
		return switch (fieldIndex) {
			case FIELD_POWER -> power;
			case FIELD_YEAR -> year;
			case FIELD_MODEL -> throw new UnsupportedOperationException("Поле 'model' не является числовым");
			default -> throw new IllegalArgumentException("Неверный индекс поля: " + fieldIndex);
		};
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}

		if(o == null || getClass() != o.getClass()) {
			return false;
		}

		Car car = (Car) o;
		return power == car.power && year == car.year && Objects.equals(model, car.model);
	}

	@Override
	public int hashCode() {
		return Objects.hash(power, model, year);
	}

	@Override
	public String toString() {
		return String.format("%d;%s;%d", power, model, year);
	}

    @Override
    public int compareTo(Car o) {
        Objects.requireNonNull(o, "Cannot compare Car with null");
        return DEFAULT_COMPARATOR.compare(this, o);
    }
}
