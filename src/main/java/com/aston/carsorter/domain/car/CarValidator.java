package com.aston.carsorter.domain.car;

import com.aston.carsorter.domain.user.ValidationException;

public final class CarValidator {

    public static final int MAX_MODEL_LENGTH = 100;
    public static final int MIN_POWER = 1;
    public static final int MAX_POWER = 2000;
    public static final int MIN_YEAR = 1886;
    public static final int MAX_YEAR = 2100;

    private CarValidator() {}

    public static void validate(String model, int power, int year) {
        if (model == null || model.isBlank()) {
            throw new ValidationException("model", "Модель не может быть пустой");
        }
        if (model.length() > MAX_MODEL_LENGTH) {
            throw new ValidationException("model", "Модель длиннее " + MAX_MODEL_LENGTH + " символов");
        }
        if (power < MIN_POWER || power > MAX_POWER) {
            throw new ValidationException(
                    "power", "Мощность должна быть от " + MIN_POWER + " до " + MAX_POWER + ", получено: " + power);
        }
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new ValidationException(
                    "year", "Год выпуска должен быть от " + MIN_YEAR + " до " + MAX_YEAR + ", получено: " + year);
        }
    }
}
