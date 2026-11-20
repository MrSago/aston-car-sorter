package com.aston.carsorter.application;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.model.Car;
import com.aston.carsorter.state.AppState;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Управляет загрузкой автомобилей и передачей операций исполнителям. */
public final class CarApplication {
    private static final Logger LOGGER = Logger.getLogger(CarApplication.class.getName());

    private final AppState state;

    /**
     * @param state существующее состояние приложения; null недопустим
     * @throws NullPointerException если state равен null
     */
    public CarApplication(AppState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    /**
     * Передаёт подготовленные данные в AppState. Копирование и сброс прежних результатов
     * выполняет AppState; сообщение об успехе записывается только после завершения загрузки.
     *
     * @param cars коллекция автомобилей, допускается пустая; null недопустим
     * @throws RuntimeException исходная ошибка AppState после записи в журнал
     */
    public void loadCars(CustomList<Car> cars) {
        try {
            state.loadCars(cars);
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Ошибка загрузки коллекции автомобилей", exception);
            throw exception;
        }
        LOGGER.log(Level.INFO, "Загружена коллекция автомобилей. Количество элементов: {0}", cars.size());
    }
}
