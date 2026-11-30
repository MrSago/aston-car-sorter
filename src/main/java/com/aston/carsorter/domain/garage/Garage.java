package com.aston.carsorter.domain.garage;

import java.util.Comparator;

public record Garage(String address, int area, int capacity) implements Comparable<Garage> {

    private static final Comparator<Garage> NATURAL_ORDER = Comparator.comparing(Garage::address)
            .thenComparingInt(Garage::area)
            .thenComparingInt(Garage::capacity);

    public Garage {
        GarageValidator.validate(address, area, capacity);
    }

    @Override
    public int compareTo(Garage other) {
        return NATURAL_ORDER.compare(this, other);
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private String address;
        private int area;
        private int capacity;

        private Builder() {}

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder area(int area) {
            this.area = area;
            return this;
        }

        public Builder capacity(int capacity) {
            this.capacity = capacity;
            return this;
        }

        public Garage build() {
            return new Garage(address, area, capacity);
        }
    }
}
