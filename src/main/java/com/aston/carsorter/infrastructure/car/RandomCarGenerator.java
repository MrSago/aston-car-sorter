package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.infrastructure.io.Generator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class RandomCarGenerator implements Generator<Car> {

    private static final List<String> MODELS = List.of(
            "Audi A4",
            "BMW X5",
            "Ford Focus",
            "Honda Civic",
            "Hyundai Solaris",
            "Kia Rio",
            "Lada Vesta",
            "Mazda 6",
            "Mercedes-Benz E200",
            "Nissan Qashqai",
            "Renault Logan",
            "Skoda Octavia",
            "Toyota Camry",
            "Volkswagen Polo");
    private static final int MIN_POWER = 60;
    private static final int MAX_POWER = 600;
    private static final int MIN_YEAR = 1980;
    private static final int MAX_YEAR = 2025;

    private final RandomGenerator random;

    public RandomCarGenerator(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Car next() {
        return Car.builder()
                .model(MODELS.get(random.nextInt(MODELS.size())))
                .power(random.nextInt(MIN_POWER, MAX_POWER + 1))
                .year(random.nextInt(MIN_YEAR, MAX_YEAR + 1))
                .build();
    }
}
