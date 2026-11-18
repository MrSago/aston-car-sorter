package com.aston.carsorter.clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class ClockTextTest {

    private static ClockText at(String instant, ZoneId zone) {
        return new ClockText(Clock.fixed(Instant.parse(instant), zone));
    }

    @Test
    void formatsTimeAsHoursMinutesSeconds() {
        assertEquals("14:05:09", at("2026-11-18T14:05:09Z", ZoneOffset.UTC).now());
    }

    @Test
    void padsSingleDigitsWithZeros() {
        assertEquals("00:00:00", at("2026-11-18T00:00:00Z", ZoneOffset.UTC).now());
    }

    @Test
    void usesTwentyFourHourFormat() {
        assertEquals("23:59:59", at("2026-11-18T23:59:59Z", ZoneOffset.UTC).now());
    }

    @Test
    void dropsFractionOfSecond() {
        assertEquals("10:20:30", at("2026-11-18T10:20:30.999Z", ZoneOffset.UTC).now());
    }

    @Test
    void showsTimeInClockZone() {
        assertEquals(
                "17:00:00",
                at("2026-11-18T12:00:00Z", ZoneId.of("Asia/Yekaterinburg")).now());
    }

    @Test
    void untilNextSecondCountsRemainingPartOfSecond() {
        assertEquals(
                Duration.ofMillis(750),
                at("2026-11-18T10:20:30.250Z", ZoneOffset.UTC).untilNextSecond());
    }

    @Test
    void untilNextSecondIsFullSecondOnExactBoundary() {
        assertEquals(
                Duration.ofSeconds(1),
                at("2026-11-18T10:20:30Z", ZoneOffset.UTC).untilNextSecond());
    }

    @Test
    void rejectsNullClock() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new ClockText(null));
        assertEquals("clock", exception.getMessage());
    }
}
