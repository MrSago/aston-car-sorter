package com.aston.carsorter.domain.garage;

import com.aston.carsorter.domain.ValidationException;

public final class GarageValidator {

    public static final int MAX_ADDRESS_LENGTH = 100;
    public static final int MIN_AREA = 1;
    public static final int MAX_AREA = 100_000;
    public static final int MIN_CAPACITY = 1;
    public static final int MAX_CAPACITY = 5000;

    private GarageValidator() {}

    public static void validate(String address, int area, int capacity) {
        if (address == null || address.isBlank()) {
            throw new ValidationException("address", "адрес не может быть пустым");
        }
        if (address.length() > MAX_ADDRESS_LENGTH) {
            throw new ValidationException("address", "адрес длиннее " + MAX_ADDRESS_LENGTH + " символов");
        }
        if (area < MIN_AREA || area > MAX_AREA) {
            throw new ValidationException(
                    "area", "площадь должна быть от " + MIN_AREA + " до " + MAX_AREA + ", получено: " + area);
        }
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new ValidationException(
                    "capacity",
                    "вместимость должна быть от " + MIN_CAPACITY + " до " + MAX_CAPACITY + ", получено: " + capacity);
        }
    }
}
