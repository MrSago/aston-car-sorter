package com.aston.carsorter.ui;

import com.aston.carsorter.application.SortDirection;
import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.domain.user.User;
import com.aston.carsorter.domain.user.UserSortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.util.List;
import java.util.Map;

public final class Presentations {

    private Presentations() {}

    public static EntityPresentation<Car> cars() {
        List<Column<Car>> columns = List.of(
                new Column<>("Модель", Car::model),
                new Column<>("Мощность, л. с.", car -> String.valueOf(car.power())),
                new Column<>("Год выпуска", car -> String.valueOf(car.year())));
        Map<SortField<Car>, String> labels = Map.of(
                CarSortField.ALL, "Все поля",
                CarSortField.MODEL, "Модель",
                CarNumericField.POWER, "Мощность",
                CarNumericField.YEAR, "Год выпуска");
        return new EntityPresentation<>(
                "Автомобили", "модель;мощность;год — по строке на автомобиль\nToyota Camry;181;2021", columns, labels);
    }

    public static EntityPresentation<User> users() {
        List<Column<User>> columns = List.of(
                new Column<>("Имя", User::name),
                new Column<>("Почта", user -> user.email().value()),
                new Column<>("Хеш пароля", user -> user.password().value()));
        Map<SortField<User>, String> labels = Map.of(
                UserSortField.ALL, "Все поля",
                UserSortField.NAME, "Имя",
                UserSortField.EMAIL, "Почта",
                UserSortField.PASSWORD, "Хеш пароля");
        return new EntityPresentation<>(
                "Пользователи",
                "имя;почта;пароль — по строке на пользователя\nАнна;anna@example.com;secret",
                columns,
                labels);
    }

    public static Map<SortAlgorithm, String> algorithmLabels() {
        return Map.of(
                SortAlgorithm.BUBBLE, "Пузырьком", SortAlgorithm.QUICK, "Быстрая", SortAlgorithm.INSERTION, "Вставкой");
    }

    public static Map<SortDirection, String> directionLabels() {
        return Map.of(SortDirection.ASCENDING, "По возрастанию", SortDirection.DESCENDING, "По убыванию");
    }
}
