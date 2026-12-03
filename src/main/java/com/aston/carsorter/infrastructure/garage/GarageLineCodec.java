package com.aston.carsorter.infrastructure.garage;

import com.aston.carsorter.domain.garage.Garage;
import com.aston.carsorter.infrastructure.io.LineCodec;
import com.aston.carsorter.infrastructure.io.LineFields;

public final class GarageLineCodec implements LineCodec<Garage> {

    @Override
    public Garage parse(String line) {
        String[] parts = LineFields.split(line, 3);
        return Garage.builder()
                .address(parts[0])
                .area(LineFields.parseInt(parts[1], "area", "площадь"))
                .capacity(LineFields.parseInt(parts[2], "capacity", "вместимость"))
                .build();
    }

    @Override
    public String format(Garage garage) {
        return LineFields.join(garage.address(), String.valueOf(garage.area()), String.valueOf(garage.capacity()));
    }
}
