package com.aston.carsorter.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.comporatorRules.CarSortingRules;
import com.aston.carsorter.model.Car;
import com.aston.carsorter.state.AppState;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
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

    // Исполнитель задаёт результат; Application сохраняет его через AppState.
    @Test
    void sortingStoresExecutorResult() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        CustomList<Car> expected = cars(second, first);
        state.loadCars(cars(first, second));
        state.setMatchCount(1);

        new CarApplication(state).sortCars((input, comparator) -> expected, CarSortingRules.BY_POWER);

        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
        assertEquals(first, state.getSortedCars().orElseThrow().get(1));
        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Повторная сортировка получает исходный порядок, а не прежний результат.
    @Test
    void repeatedSortUsesLoadedCars() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first, second));
        CarApplication application = new CarApplication(state);
        application.sortCars((input, comparator) -> cars(second, first), CarSortingRules.BY_POWER);
        AtomicReference<CustomList<Car>> received = new AtomicReference<>();

        application.sortCars((input, comparator) -> {
            received.set(input.copy());
            return cars(first, second);
        }, CarSortingRules.BY_MODEL);

        assertEquals(first, received.get().get(0));
        assertEquals(second, received.get().get(1));
    }

    // Компаратор передаётся исполнителю без подмены.
    @Test
    void sortingPassesComparatorToExecutor() {
        AppState state = new AppState();
        state.loadCars(cars(car(150, "Toyota", 2020)));
        Comparator<Car> comparator = CarSortingRules.BY_YEAR.reversed();
        AtomicReference<Comparator<Car>> received = new AtomicReference<>();

        new CarApplication(state).sortCars((input, suppliedComparator) -> {
            received.set(suppliedComparator);
            return input;
        }, comparator);

        assertSame(comparator, received.get());
    }

    // Изменение рабочей копии исполнителем не влияет на исходную коллекцию.
    @Test
    void executorMutationDoesNotChangeLoadedCars() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first, second));

        new CarApplication(state).sortCars((input, comparator) -> {
            input.set(0, second);
            input.set(1, first);
            return input;
        }, CarSortingRules.BY_POWER);

        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(second, state.getLoadedCars().orElseThrow().get(1));
        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
    }

    // Успешный повторный вызов заменяет прежний сохранённый результат.
    @Test
    void repeatedSortReplacesPreviousResult() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first, second));
        CarApplication application = new CarApplication(state);
        application.sortCars((input, comparator) -> cars(first, second), CarSortingRules.BY_POWER);

        application.sortCars((input, comparator) -> cars(second, first), CarSortingRules.BY_MODEL);

        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
        assertEquals(first, state.getSortedCars().orElseThrow().get(1));
    }

    // Отсутствие загрузки запрещает запуск исполнителя.
    @Test
    void sortingBeforeLoadFails() {
        AppState state = new AppState();
        CarSortExecutor executor = (input, comparator) -> input;

        assertThrows(
                IllegalStateException.class,
                () -> new CarApplication(state).sortCars(executor, CarSortingRules.BY_POWER));
    }

    // Пустая загруженная коллекция передаётся исполнителю как допустимые данные.
    @Test
    void sortingAcceptsEmptyCollection() {
        AppState state = new AppState();
        state.loadCars(cars());
        int[] receivedSize = {-1};

        new CarApplication(state).sortCars((input, comparator) -> {
            receivedSize[0] = input.size();
            return input;
        }, CarSortingRules.BY_POWER);

        assertEquals(0, receivedSize[0]);
        assertEquals(0, state.getSortedCars().orElseThrow().size());
    }

    // Исполнитель обязателен для вызова сортировки.
    @Test
    void sortingRejectsNullExecutor() {
        AppState state = new AppState();
        state.loadCars(cars());

        assertThrows(NullPointerException.class, () -> new CarApplication(state).sortCars(null, CarSortingRules.BY_POWER));
    }

    // Компаратор обязателен для вызова сортировки.
    @Test
    void sortingRejectsNullComparator() {
        AppState state = new AppState();
        state.loadCars(cars());

        assertThrows(NullPointerException.class, () -> new CarApplication(state).sortCars((input, comparator) -> input, null));
    }

    // Null-результат отклоняется до обновления ранее сохранённого результата.
    @Test
    void nullSortResultPreservesPreviousResult() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        state.loadCars(cars(first));
        state.setSortedCars(cars(first));

        assertThrows(
                NullPointerException.class,
                () -> new CarApplication(state).sortCars((input, comparator) -> null, CarSortingRules.BY_POWER));

        assertEquals(first, state.getSortedCars().orElseThrow().get(0));
    }

    // Исключение исполнителя передаётся без замены.
    @Test
    void executorExceptionIsPropagated() {
        AppState state = new AppState();
        state.loadCars(cars());
        IllegalStateException expected = new IllegalStateException("Ошибка тестового исполнителя");

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> new CarApplication(state).sortCars((input, comparator) -> {
                    throw expected;
                }, CarSortingRules.BY_POWER));

        assertSame(expected, actual);
    }

    // Ошибка исполнителя не заменяет предыдущий результат сортировки.
    @Test
    void executorFailurePreservesPreviousResult() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        state.loadCars(cars(first));
        state.setSortedCars(cars(first));

        assertThrows(
                IllegalArgumentException.class,
                () -> new CarApplication(state).sortCars((input, comparator) -> {
                    throw new IllegalArgumentException("Ошибка тестового исполнителя");
                }, CarSortingRules.BY_POWER));

        assertEquals(first, state.getSortedCars().orElseThrow().get(0));
    }

    // Журнал фиксирует начало, успешное завершение с длительностью и исходную ошибку.
    @Test
    void sortingLogsStartSuccessAndFailure() throws Exception {
        Logger logger = Logger.getLogger(CarApplication.class.getName());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StreamHandler handler = new StreamHandler(output, new SimpleFormatter());
        handler.setEncoding(StandardCharsets.UTF_8.name());
        handler.setLevel(Level.ALL);
        Level originalLevel = logger.getLevel();
        boolean originalUseParentHandlers = logger.getUseParentHandlers();
        logger.setLevel(Level.ALL);
        logger.setUseParentHandlers(false);
        logger.addHandler(handler);
        try {
            AppState state = new AppState();
            state.loadCars(cars(car(150, "Toyota", 2020), car(120, "Ford", 2018)));
            CarApplication application = new CarApplication(state);
            application.sortCars((input, comparator) -> input, CarSortingRules.BY_POWER);
            assertThrows(
                    IllegalStateException.class,
                    () -> application.sortCars((input, comparator) -> {
                        throw new IllegalStateException("Ошибка тестового исполнителя");
                    }, CarSortingRules.BY_POWER));
            handler.flush();
            String log = output.toString(StandardCharsets.UTF_8);

            assertTrue(log.contains("Начало сортировки автомобилей. Количество элементов: 2"));
            assertTrue(log.contains("Сортировка завершена. Элементов результата: 2; длительность:"));
            assertTrue(log.contains("Ошибка сортировки автомобилей"));
            assertTrue(log.contains("Ошибка тестового исполнителя"));
        } finally {
            logger.removeHandler(handler);
            logger.setLevel(originalLevel);
            logger.setUseParentHandlers(originalUseParentHandlers);
            handler.close();
        }
    }
}
