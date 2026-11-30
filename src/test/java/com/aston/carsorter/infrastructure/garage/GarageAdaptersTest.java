package com.aston.carsorter.infrastructure.garage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.domain.ValidationException;
import com.aston.carsorter.domain.garage.Garage;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class GarageAdaptersTest {

    private final GarageLineCodec codec = new GarageLineCodec();

    @Test
    void parsesAndFormatsInComponentOrder() {
        Garage garage = codec.parse(" токио, сибуя, дзингумаэ, 1-2-3 ; 40 ;2");

        assertEquals(new Garage("токио, сибуя, дзингумаэ, 1-2-3", 40, 2), garage);
        assertEquals("токио, сибуя, дзингумаэ, 1-2-3;40;2", codec.format(garage));
        assertEquals(garage, codec.parse(codec.format(garage)));
    }

    @Test
    void rejectsMalformedLinesWithFieldName() {
        assertEquals(
                "line",
                assertThrows(ValidationException.class, () -> codec.parse("A;1"))
                        .field());
        assertEquals(
                "area",
                assertThrows(ValidationException.class, () -> codec.parse("A;x;2"))
                        .field());
        assertEquals(
                "capacity",
                assertThrows(ValidationException.class, () -> codec.parse("A;40;0"))
                        .field());
    }

    @Test
    void generatesValidTokyoGaragesDeterministically() {
        RandomGarageGenerator first = new RandomGarageGenerator(new SplittableRandom(5));
        RandomGarageGenerator second = new RandomGarageGenerator(new SplittableRandom(5));

        for (int i = 0; i < 1000; i++) {
            Garage garage = first.next();
            assertEquals(garage, second.next());
            assertTrue(garage.address().matches("токио, [а-яё-]+, [а-яё-]+, \\d+-\\d+-\\d+"), garage::toString);
            assertTrue(garage.capacity() * 18 <= garage.area(), garage::toString);
        }
    }
}
