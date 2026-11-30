package com.aston.carsorter.infrastructure.car;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.domain.ValidationException;
import com.aston.carsorter.domain.car.Car;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class CarAdaptersTest {

    private final CarLineCodec codec = new CarLineCodec();

    @Test
    void parsesAndFormatsInComponentOrder() {
        Car car = codec.parse(" Toyota Camry ; 181 ;2021");

        assertEquals(new Car("Toyota Camry", 181, 2021), car);
        assertEquals("Toyota Camry;181;2021", codec.format(car));
        assertEquals(car, codec.parse(codec.format(car)));
    }

    @Test
    void rejectsMalformedLinesWithFieldName() {
        assertEquals(
                "line",
                assertThrows(ValidationException.class, () -> codec.parse("A;1"))
                        .field());
        assertEquals(
                "power",
                assertThrows(ValidationException.class, () -> codec.parse("A;x;2000"))
                        .field());
        assertEquals(
                "year",
                assertThrows(ValidationException.class, () -> codec.parse("A;100;1700"))
                        .field());
    }

    @Test
    void generatesValidCarsDeterministically() {
        RandomCarGenerator first = new RandomCarGenerator(new SplittableRandom(5));
        RandomCarGenerator second = new RandomCarGenerator(new SplittableRandom(5));

        for (int i = 0; i < 100; i++) {
            assertEquals(first.next(), second.next());
        }
    }

    @Test
    void generatesJdmCarsDeterministicallyWithinYearRange() {
        JdmCarRandomGenerator first = new JdmCarRandomGenerator(new SplittableRandom(5));
        JdmCarRandomGenerator second = new JdmCarRandomGenerator(new SplittableRandom(5));

        for (int i = 0; i < 1000; i++) {
            Car car = first.next();
            assertEquals(car, second.next());
            assertTrue(car.year() >= 1969 && car.year() <= 2025, car::toString);
        }
    }
}
