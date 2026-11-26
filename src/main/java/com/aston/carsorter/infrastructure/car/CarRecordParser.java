package com.aston.carsorter.infrastructure.car;

import com.aston.carsorter.domain.DataLoadException;
import com.aston.carsorter.domain.ValidationException;
import com.aston.carsorter.domain.car.Car;

final class CarRecordParser implements RecordParser<Car> {

    private static final String DELIMITER = ";";
    private static final int EXPECTED_FIELDS = 3;

    @Override
    public Car parseManual(String rawLine) {
        if (rawLine == null || rawLine.isBlank()) {
            throw new IllegalArgumentException("Пустая строка. Ожидается формат: Модель; Год; Мощность");
        }
        String[] parts = rawLine.split(DELIMITER, -1);
        if (parts.length != EXPECTED_FIELDS) {
            throw new IllegalArgumentException(
                    "Неверное количество полей (" + parts.length + "). Ожидается 3 поля через ';'");
        }
        return new Car.Builder()
                .model(parts[0].trim())
                .year(parseInt(parts[1].trim(), "Год выпуска"))
                .power(parseInt(parts[2].trim(), "Мощность (л.с.)"))
                .build();
    }

    @Override
    public Car parseFileRecord(String rawLine, String currentBrand, int lineNumber) throws DataLoadException {
        if (currentBrand == null || currentBrand.isBlank()) {
            throw new DataLoadException(
                    "строка " + lineNumber + ": запись автомобиля встречена до заголовка #Марка");
        }
        String[] parts = rawLine.split(DELIMITER, -1);
        if (parts.length != EXPECTED_FIELDS) {
            throw new DataLoadException(
                    "строка " + lineNumber + ": ожидается 3 поля через ';', получено: " + parts.length);
        }
        String rawModel = parts[0].trim();
        if (rawModel.isEmpty()) {
            throw new DataLoadException("строка " + lineNumber + ": название модели не может быть пустым");
        }
        try {
            return new Car.Builder()
                    .model(currentBrand + " " + rawModel)
                    .year(parseInt(parts[1].trim(), "шод выпуска"))
                    .power(parseInt(parts[2].trim(), "мощность (л.с.)"))
                    .build();
        } catch (IllegalArgumentException e) {
            throw new DataLoadException("строка " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    private static int parseInt(String value, String fieldName) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException("поле '" + fieldName + "' не может быть пустым");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("поле '" + fieldName + "' должно быть целым числом: '" + value + "'", e);
        }
    }
}

