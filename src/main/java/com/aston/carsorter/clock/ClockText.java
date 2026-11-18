package com.aston.carsorter.clock;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class ClockText {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private final Clock clock;

    public ClockText(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public static ClockText system() {
        return new ClockText(Clock.systemDefaultZone());
    }

    public String now() {
        return LocalTime.now(clock).format(FORMAT);
    }

    public Duration untilNextSecond() {
        return Duration.ofNanos(NANOS_PER_SECOND - clock.instant().getNano());
    }
}
