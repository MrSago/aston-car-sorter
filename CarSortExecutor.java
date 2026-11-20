package com.aston.carsorter.application;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.model.Car;
import java.util.Comparator;

@FunctionalInterface
public interface CarSortExecutor {
    CustomList<Car> sort(CustomList<Car> cars, Comparator<Car> comparator);
}
