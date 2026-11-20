package com.aston.carsorter.application;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.model.Car;
import com.aston.carsorter.port.DataWriter;
import com.aston.carsorter.state.AppState;
import java.io.IOException;
import java.util.Comparator;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Управляет загрузкой коллекции автомобилей и передачей операций подключённым исполнителям. */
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

    /**
     * Передаёт копию исходной коллекции подключённому исполнителю и сохраняет его результат.
     * Результат становится доступен только после успешного завершения исполнителя.
     *
     * @param executor исполнитель сортировки
     * @param comparator компаратор выбранного порядка
     * @throws NullPointerException если executor, comparator или результат исполнителя равен null
     * @throws IllegalStateException если исходные данные ещё не загружены
     */
    public void sortCars(CarSortExecutor executor, Comparator<Car> comparator) {
        long startTime = System.nanoTime();
        try {
            Objects.requireNonNull(executor, "executor");
            Objects.requireNonNull(comparator, "comparator");
            CustomList<Car> loadedCars = state.getLoadedCars()
                    .orElseThrow(() -> new IllegalStateException("Исходная коллекция автомобилей не загружена"));

            LOGGER.log(Level.INFO, "Начало сортировки автомобилей. Количество элементов: {0}", loadedCars.size());
            CustomList<Car> result = Objects.requireNonNull(executor.sort(loadedCars, comparator), "result");
            state.setSortedCars(result);

            long duration = System.nanoTime() - startTime;
            LOGGER.log(
                    Level.INFO,
                    "Сортировка завершена. Элементов результата: {0}; длительность: {1} нс",
                    new Object[] {result.size(), duration});
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Ошибка сортировки автомобилей", exception);
            throw exception;
        }
    }

    /**
     * Передаёт исполнителю копию исходной коллекции и сохраняет допустимое число совпадений.
     * AppState обновляется только после успешного возврата и проверки результата.
     *
     * @param executor исполнитель подсчёта
     * @param target автомобиль для поиска совпадений по {@link Car#equals(Object)}
     * @throws NullPointerException если executor или target равен null
     * @throws IllegalStateException если исходные данные ещё не загружены
     * @throws IllegalArgumentException если результат меньше нуля или превышает размер коллекции
     */
    public void countCars(CarCountExecutor executor, Car target) {
        long startTime = System.nanoTime();
        try {
            Objects.requireNonNull(executor, "executor");
            Objects.requireNonNull(target, "target");
            CustomList<Car> loadedCars = state.getLoadedCars()
                    .orElseThrow(() -> new IllegalStateException("Исходная коллекция автомобилей не загружена"));
            int originalSize = loadedCars.size();

            LOGGER.log(Level.INFO, "Начало подсчёта совпадений. Количество элементов: {0}", originalSize);
            int count = executor.count(loadedCars, target);
            if (count < 0 || count > originalSize) {
                throw new IllegalArgumentException("Результат подсчёта вне допустимого диапазона: " + count);
            }
            state.setMatchCount(count);

            long duration = System.nanoTime() - startTime;
            LOGGER.log(
                    Level.INFO,
                    "Подсчёт завершён. Количество совпадений: {0}; длительность: {1} нс",
                    new Object[] {count, duration});
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Ошибка подсчёта совпадений", exception);
            throw exception;
        }
    }

    /** Передаёт построчное представление сохранённой сортировки подключённому исполнителю записи. */
    public void saveSortedCars(DataWriter writer) throws IOException {
        long startTime = System.nanoTime();
        try {
            Objects.requireNonNull(writer, "writer");
            CustomList<Car> sortedCars = state.getSortedCars()
                    .orElseThrow(() -> new IllegalStateException("Результат сортировки отсутствует"));

            int count = sortedCars.size();
            LOGGER.log(Level.INFO, "Начало сохранения результата сортировки. Количество записей: {0}", count);
            StringBuilder text = new StringBuilder();
            for (Car car : sortedCars) {
                text.append(car).append('\n');
            }
            writer.append(text.toString());

            long duration = System.nanoTime() - startTime;
            LOGGER.log(
                    Level.INFO,
                    "Результат сортировки сохранён. Количество записей: {0}; длительность: {1} нс",
                    new Object[] {count, duration});
        } catch (IOException exception) {
            LOGGER.log(Level.SEVERE, "Ошибка сохранения результата сортировки", exception);
            throw exception;
        } catch (RuntimeException exception) {
            LOGGER.log(Level.SEVERE, "Ошибка сохранения результата сортировки", exception);
            throw exception;
        }
    }
}
