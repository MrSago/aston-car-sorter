package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.infrastructure.io.LineCodec;
import com.aston.carsorter.infrastructure.io.LineFields;

public final class CarLineCodec implements LineCodec<Car> {

    @Override
    public Car parse(String line) {
        String[] parts = LineFields.split(line, 3);
        return Car.builder()
                .model(parts[0])
                .power(LineFields.parseInt(parts[1], "power", "Мощность"))
                .year(LineFields.parseInt(parts[2], "year", "Год выпуска"))
                .build();
    }

    @Override
    public String format(Car car) {
        return LineFields.join(car.model(), String.valueOf(car.power()), String.valueOf(car.year()));
    }
}
