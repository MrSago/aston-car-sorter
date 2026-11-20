package com.aston.carsorter.application;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.model.Car;

/** Вычисляет число автомобилей, совпадающих с заданным целевым объектом. */
@FunctionalInterface
public interface CarCountExecutor {
    /** Считает элементы cars, равные target по {@link Car#equals(Object)}. */
    int count(CustomList<Car> cars, Car target);
}
