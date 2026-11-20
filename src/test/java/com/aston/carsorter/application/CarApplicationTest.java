package com.aston.carsorter.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.comporatorRules.CarSortingRules;
import com.aston.carsorter.model.Car;
import com.aston.carsorter.port.DataWriter;
import com.aston.carsorter.state.AppState;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
import java.util.logging.StreamHandler;
import org.junit.jupiter.api.Test;

class CarApplicationTest {
    private static Car car(int power, String model, int year) {
        return Car.builder().power(power).model(model).year(year).build();
    }

    private static CustomList<Car> cars(Car... values) {
        CustomList<Car> result = new CustomList<>();
        for (Car value : values) {
            result.add(value);
        }
        return result;
    }

    // Проверяется загрузка через переданный AppState и сохранение независимой копии.
    @Test
    void loadsCarsIntoProvidedState() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        CustomList<Car> input = cars(first, second);

        new CarApplication(state).loadCars(input);
        input.set(0, second);

        assertEquals(2, state.getLoadedCars().orElseThrow().size());
        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(second, state.getLoadedCars().orElseThrow().get(1));
    }

    // Новая загрузка должна удалить результаты, относящиеся к прежним данным.
    @Test
    void reloadClearsPreviousResults() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        CarApplication application = new CarApplication(state);
        application.loadCars(cars(first));
        state.setSortedCars(cars(first));
        state.setMatchCount(1);

        application.loadCars(cars(second));

        assertEquals(second, state.getLoadedCars().orElseThrow().get(0));
        assertTrue(state.getSortedCars().isEmpty());
        assertFalse(state.getMatchCount().isPresent());
    }

    // Пустая коллекция является успешной загрузкой, а не отсутствием данных.
    @Test
    void acceptsEmptyCollection() {
        AppState state = new AppState();

        new CarApplication(state).loadCars(cars());

        assertEquals(0, state.getLoadedCars().orElseThrow().size());
    }

    // Ошибка AppState передаётся без замены и не сбрасывает прежнее состояние.
    @Test
    void nullInputPreservesStateAndException() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        state.loadCars(cars(first));
        state.setSortedCars(cars(first));
        state.setMatchCount(1);
        CarApplication application = new CarApplication(state);

        NullPointerException exception = assertThrows(NullPointerException.class, () -> application.loadCars(null));

        assertEquals("cars", exception.getMessage());
        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(first, state.getSortedCars().orElseThrow().get(0));
        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Журнал должен содержать число элементов и исходную причину ошибки.
    @Test
    void logsSuccessAndOriginalFailure() throws Exception {
        Logger logger = Logger.getLogger(CarApplication.class.getName());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StreamHandler handler = new StreamHandler(output, new SimpleFormatter());
        handler.setEncoding(StandardCharsets.UTF_8.name());
        handler.setLevel(Level.ALL);
        AtomicReference<Throwable> loggedFailure = new AtomicReference<>();
        handler.setFilter(record -> {
            if (record.getThrown() != null) {
                loggedFailure.set(record.getThrown());
            }
            return true;
        });
        Level originalLevel = logger.getLevel();
        boolean originalUseParentHandlers = logger.getUseParentHandlers();
        logger.setLevel(Level.ALL);
        logger.setUseParentHandlers(false);
        logger.addHandler(handler);
        try {
            CarApplication application = new CarApplication(new AppState());
            application.loadCars(cars(car(150, "Toyota", 2020), car(120, "Ford", 2018)));
            NullPointerException exception = assertThrows(NullPointerException.class, () -> application.loadCars(null));
            handler.flush();
            String log = output.toString(StandardCharsets.UTF_8);

            assertTrue(log.contains("Загружена коллекция автомобилей. Количество элементов: 2"));
            assertTrue(log.contains("Ошибка загрузки коллекции автомобилей"));
            assertTrue(log.contains(exception.getClass().getName()));
            assertTrue(log.contains("cars"));
            assertSame(exception, loggedFailure.get());
        } finally {
            logger.removeHandler(handler);
            logger.setLevel(originalLevel);
            logger.setUseParentHandlers(originalUseParentHandlers);
            handler.close();
        }
    }

    // Конструктор требует уже существующий AppState.
    @Test
    void rejectsNullState() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> new CarApplication(null));
        assertEquals("state", exception.getMessage());
    }
}
