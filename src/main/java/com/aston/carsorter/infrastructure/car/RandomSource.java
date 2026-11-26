package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.domain.car
import java.time.Year;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

public class RandomSource<T> implements DataSource<T> {

    private final Random random;
    private final Function<Random, T> generator;

    public RandomSource(Function<Random, T> generator) {
        this(new Random(), generator);
    }

    public RandomSource(Random random, Function<Random, T> generator) {
        this.random = Objects.requireNonNull(random, "экземпляр Random не может быть null");
        this.generator = Objects.requireNonNull(generator, "генератор объектов (generator) не может быть null");
    }

    @Override
    public SimpleList<T> load(int count) {
        if (count <= 0) {
            throw new IllegalArgumentException("количество элементов должно быть больше нуля: " + count);
        }

        SimpleList<T> result = new CustomList<>();
        Stream.generate(() -> generator.apply(random)).limit(count).forEach(result::add);

        return result;
    }
}
