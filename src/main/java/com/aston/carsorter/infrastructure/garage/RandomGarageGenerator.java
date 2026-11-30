package com.aston.carsorter.infrastructure.garage;

import com.aston.carsorter.domain.garage.Garage;
import com.aston.carsorter.infrastructure.io.Generator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class RandomGarageGenerator implements Generator<Garage> {

    private static final List<District> DISTRICTS = List.of(
            new District("сибуя", "дзингумаэ"),
            new District("сибуя", "догэндзака"),
            new District("сибуя", "эбису"),
            new District("синдзюку", "кабуки-тё"),
            new District("синдзюку", "ниси-синдзюку"),
            new District("синдзюку", "такаданобаба"),
            new District("минато", "роппонги"),
            new District("минато", "акасака"),
            new District("минато", "сибаура"),
            new District("минато", "одайба"),
            new District("тиёда", "акихабара"),
            new District("тиёда", "маруноути"),
            new District("тюо", "гиндза"),
            new District("тюо", "цукидзи"),
            new District("тайто", "асакуса"),
            new District("тайто", "уэно"),
            new District("тосима", "икэбукуро"),
            new District("мэгуро", "накамэгуро"),
            new District("сэтагая", "симокитадзава"),
            new District("сэтагая", "сангэндзяя"),
            new District("синагава", "осаки"),
            new District("ота", "камата"),
            new District("кото", "тоёсу"),
            new District("сумида", "осиагэ"),
            new District("нэрима", "хикаригаока"),
            new District("эдогава", "касай"));
    private static final int MAX_CHOME = 7;
    private static final int MAX_BANCHI = 30;
    private static final int MAX_GO = 20;
    private static final int MIN_AREA = 18;
    private static final int MAX_AREA = 5000;
    private static final int AREA_PER_CAR = 18;

    private final RandomGenerator random;

    public RandomGarageGenerator(RandomGenerator random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Garage next() {
        District district = DISTRICTS.get(random.nextInt(DISTRICTS.size()));
        String address = "токио, " + district.ward() + ", " + district.neighborhood() + ", "
                + random.nextInt(1, MAX_CHOME + 1) + "-" + random.nextInt(1, MAX_BANCHI + 1) + "-"
                + random.nextInt(1, MAX_GO + 1);
        int area = random.nextInt(MIN_AREA, MAX_AREA + 1);
        int capacity = random.nextInt(1, area / AREA_PER_CAR + 1);
        return Garage.builder().address(address).area(area).capacity(capacity).build();
    }

    private record District(String ward, String neighborhood) {}
}
