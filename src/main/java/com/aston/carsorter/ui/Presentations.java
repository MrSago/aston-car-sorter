package com.aston.carsorter.ui;

import com.aston.carsorter.application.SortDirection;
import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.domain.garage.Garage;
import com.aston.carsorter.domain.garage.GarageNumericField;
import com.aston.carsorter.domain.garage.GarageSortField;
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

    public static EntityPresentation<Garage> garages() {
        List<Column<Garage>> columns = List.of(
                new Column<>("Адрес", Garage::address),
                new Column<>("Площадь, м²", garage -> String.valueOf(garage.area())),
                new Column<>("Вместимость, машин", garage -> String.valueOf(garage.capacity())));
        Map<SortField<Garage>, String> labels = Map.of(
                GarageSortField.ALL, "Все поля",
                GarageSortField.ADDRESS, "Адрес",
                GarageNumericField.AREA, "Площадь",
                GarageNumericField.CAPACITY, "Вместимость");
        return new EntityPresentation<>(
                "Гаражи",
                "адрес;площадь;вместимость — по строке на гараж\nтокио, сибуя, дзингумаэ, 1-2-3;40;2",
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
