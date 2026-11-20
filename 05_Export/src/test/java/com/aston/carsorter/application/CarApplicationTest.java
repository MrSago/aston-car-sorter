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

    // Результат исполнителя сохраняется только после проверки диапазона.
    @Test
    void countingStoresExecutorResult() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(target, car(120, "Ford", 2018), car(150, "Toyota", 2020)));

        new CarApplication(state).countCars((input, suppliedTarget) -> {
            assertEquals(3, input.size());
            assertSame(target, suppliedTarget);
            return 2;
        }, target);

        assertEquals(2, state.getMatchCount().orElseThrow());
    }

    // Нулевой результат сохраняется как выполненный подсчёт.
    @Test
    void countingStoresZeroWhenThereAreNoMatches() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(car(120, "Ford", 2018)));

        new CarApplication(state).countCars((input, suppliedTarget) -> 0, target);

        assertTrue(state.getMatchCount().isPresent());
        assertEquals(0, state.getMatchCount().orElseThrow());
    }

    // Пустая загруженная коллекция отличается от отсутствующей загрузки.
    @Test
    void countingAcceptsEmptyCollection() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars());

        new CarApplication(state).countCars((input, suppliedTarget) -> {
            assertEquals(0, input.size());
            return 0;
        }, target);

        assertEquals(0, state.getMatchCount().orElseThrow());
    }

    // Исполнитель не запускается до загрузки исходных данных.
    @Test
    void countingBeforeLoadFails() {
        AtomicReference<Boolean> invoked = new AtomicReference<>(false);

        assertThrows(
                IllegalStateException.class,
                () -> new CarApplication(new AppState()).countCars((input, target) -> {
                    invoked.set(true);
                    return 0;
                }, car(150, "Toyota", 2020)));

        assertFalse(invoked.get());
    }

    // Для подсчёта берётся исходный набор, даже если уже сохранена сортировка.
    @Test
    void countingUsesLoadedCarsInsteadOfSortedResult() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(second, first));
        AtomicReference<CustomList<Car>> received = new AtomicReference<>();

        new CarApplication(state).countCars((input, target) -> {
            received.set(input.copy());
            return 1;
        }, first);

        assertEquals(first, received.get().get(0));
        assertEquals(second, received.get().get(1));
    }

    // Объект поиска передаётся исполнителю без подмены.
    @Test
    void countingPassesTargetToExecutor() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(target));
        AtomicReference<Car> received = new AtomicReference<>();

        new CarApplication(state).countCars((input, suppliedTarget) -> {
            received.set(suppliedTarget);
            return 1;
        }, target);

        assertSame(target, received.get());
    }

    // Изменение рабочей копии исполнителем не затрагивает загруженные данные.
    @Test
    void countingExecutorMutationDoesNotChangeLoadedCars() {
        AppState state = new AppState();
        Car original = car(150, "Toyota", 2020);
        Car replacement = car(120, "Ford", 2018);
        state.loadCars(cars(original, replacement));

        new CarApplication(state).countCars((input, target) -> {
            input.set(0, replacement);
            input.set(1, original);
            return 1;
        }, original);

        assertEquals(original, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(replacement, state.getLoadedCars().orElseThrow().get(1));
    }

    // Повторный подсчёт заменяет сохранённое значение.
    @Test
    void repeatedCountingReplacesPreviousResult() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(target, target, target));
        CarApplication application = new CarApplication(state);
        application.countCars((input, suppliedTarget) -> 3, target);

        application.countCars((input, suppliedTarget) -> 1, target);

        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Исполнитель обязателен для операции подсчёта.
    @Test
    void countingRejectsNullExecutor() {
        AppState state = new AppState();
        state.loadCars(cars());

        assertThrows(
                NullPointerException.class,
                () -> new CarApplication(state).countCars(null, car(150, "Toyota", 2020)));
    }

    // Целевой автомобиль обязателен для операции подсчёта.
    @Test
    void countingRejectsNullTarget() {
        AppState state = new AppState();
        state.loadCars(cars());

        assertThrows(NullPointerException.class, () -> new CarApplication(state).countCars((input, target) -> 0, null));
    }

    // Отрицательный ответ отклоняется без потери предыдущего результата.
    @Test
    void negativeCountPreservesPreviousResult() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(target));
        state.setMatchCount(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new CarApplication(state).countCars((input, suppliedTarget) -> -1, target));

        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Ответ больше числа элементов отклоняется до обновления AppState.
    @Test
    void excessiveCountPreservesPreviousResult() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(target, target));
        state.setMatchCount(1);

        assertThrows(
                IllegalArgumentException.class,
                () -> new CarApplication(state).countCars((input, suppliedTarget) -> 3, target));

        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Проверка результата использует исходный размер, даже если исполнитель изменил рабочую копию.
    @Test
    void countAboveOriginalSizeIsRejectedAfterExecutorAddsElement() {
        AppState state = new AppState();
        Car original = car(150, "Toyota", 2020);
        state.loadCars(cars(original));
        state.setMatchCount(0);

        assertThrows(
                IllegalArgumentException.class,
                () -> new CarApplication(state).countCars((input, target) -> {
                    input.add(car(120, "Ford", 2018));
                    return 2;
                }, original));

        assertEquals(0, state.getMatchCount().orElseThrow());
        assertEquals(1, state.getLoadedCars().orElseThrow().size());
    }

    // Исключение исполнителя передаётся без замены и сохраняет предыдущий результат.
    @Test
    void countingExecutorExceptionIsPropagatedAndPreservesState() {
        AppState state = new AppState();
        Car target = car(150, "Toyota", 2020);
        state.loadCars(cars(target));
        state.setMatchCount(1);
        IllegalStateException expected = new IllegalStateException("Ошибка тестового исполнителя");

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> new CarApplication(state).countCars((input, suppliedTarget) -> {
                    throw expected;
                }, target));

        assertSame(expected, actual);
        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Подсчёт сохраняет ранее выполненную сортировку.
    @Test
    void countingDoesNotChangeSortedResult() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(second, first));

        new CarApplication(state).countCars((input, target) -> 1, first);

        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
        assertEquals(first, state.getSortedCars().orElseThrow().get(1));
    }

    // Журнал содержит начало, успех с длительностью и исходное исключение.
    @Test
    void countingLogsStartSuccessAndFailure() throws Exception {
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
            AppState state = new AppState();
            Car target = car(150, "Toyota", 2020);
            state.loadCars(cars(target, car(120, "Ford", 2018)));
            CarApplication application = new CarApplication(state);
            application.countCars((input, suppliedTarget) -> 1, target);
            IllegalArgumentException failure = new IllegalArgumentException("Ошибка тестового подсчёта");
            assertThrows(
                    IllegalArgumentException.class,
                    () -> application.countCars((input, suppliedTarget) -> {
                        throw failure;
                    }, target));
            handler.flush();
            String log = output.toString(StandardCharsets.UTF_8);

            assertTrue(log.contains("Начало подсчёта совпадений. Количество элементов: 2"));
            assertTrue(log.contains("Подсчёт завершён. Количество совпадений: 1; длительность:"));
            assertTrue(log.contains("Ошибка подсчёта совпадений"));
            assertTrue(log.contains("Ошибка тестового подсчёта"));
            assertSame(failure, loggedFailure.get());
        } finally {
            logger.removeHandler(handler);
            logger.setLevel(originalLevel);
            logger.setUseParentHandlers(originalUseParentHandlers);
            handler.close();
        }
    }

    // Сохранение передаёт несколько автомобилей в ожидаемом текстовом виде.
    @Test
    void savingPassesMultipleCarsToWriter() throws IOException {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(200, "BMW", 2022);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(first, second));
        AtomicReference<String> writtenText = new AtomicReference<>();

        new CarApplication(state).saveSortedCars(writtenText::set);

        assertEquals("150;Toyota;2020\n200;BMW;2022\n", writtenText.get());
    }

    // Формат каждой строки берётся из Car.toString() без заголовка.
    @Test
    void savingUsesCarToStringFormat() throws IOException {
        AppState state = new AppState();
        Car vehicle = car(250, "Audi", 2023);
        state.loadCars(cars(vehicle));
        state.setSortedCars(cars(vehicle));
        AtomicReference<String> writtenText = new AtomicReference<>();

        new CarApplication(state).saveSortedCars(writtenText::set);

        assertEquals(vehicle.toString() + "\n", writtenText.get());
    }

    // Порядок сохранённых строк совпадает с порядком результата сортировки.
    @Test
    void savingPreservesSortedOrder() throws IOException {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(200, "BMW", 2022);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(second, first));
        AtomicReference<String> writtenText = new AtomicReference<>();

        new CarApplication(state).saveSortedCars(writtenText::set);

        assertEquals("200;BMW;2022\n150;Toyota;2020\n", writtenText.get());
    }

    // После последней записи также передаётся символ LF.
    @Test
    void savingAddsTrailingNewline() throws IOException {
        AppState state = new AppState();
        Car vehicle = car(150, "Toyota", 2020);
        state.loadCars(cars(vehicle));
        state.setSortedCars(cars(vehicle));
        AtomicReference<String> writtenText = new AtomicReference<>();

        new CarApplication(state).saveSortedCars(writtenText::set);

        assertTrue(writtenText.get().endsWith("\n"));
    }

    // Весь результат передаётся writer одним вызовом append.
    @Test
    void savingCallsAppendOnceWithWholeText() throws IOException {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(200, "BMW", 2022);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(first, second));
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<String> writtenText = new AtomicReference<>();
        DataWriter writer = text -> {
            calls.incrementAndGet();
            writtenText.set(text);
        };

        new CarApplication(state).saveSortedCars(writer);

        assertEquals(1, calls.get());
        assertEquals("150;Toyota;2020\n200;BMW;2022\n", writtenText.get());
    }

    // Пустой результат передаётся как пустая строка и считается успешным сохранением.
    @Test
    void savingAcceptsEmptySortedResult() throws IOException {
        AppState state = new AppState();
        state.loadCars(cars());
        state.setSortedCars(cars());
        AtomicInteger calls = new AtomicInteger();
        AtomicReference<String> writtenText = new AtomicReference<>();

        new CarApplication(state).saveSortedCars(text -> {
            calls.incrementAndGet();
            writtenText.set(text);
        });

        assertEquals(1, calls.get());
        assertEquals("", writtenText.get());
    }

    // До появления результата сортировки writer не вызывается.
    @Test
    void savingBeforeSortFails() {
        AppState state = new AppState();
        state.loadCars(cars(car(150, "Toyota", 2020)));
        AtomicInteger calls = new AtomicInteger();

        assertThrows(
                IllegalStateException.class,
                () -> new CarApplication(state).saveSortedCars(text -> calls.incrementAndGet()));

        assertEquals(0, calls.get());
    }

    // Writer обязателен для сохранения результата.
    @Test
    void savingRejectsNullWriter() {
        AppState state = new AppState();
        Car vehicle = car(150, "Toyota", 2020);
        state.loadCars(cars(vehicle));
        state.setSortedCars(cars(vehicle));

        assertThrows(NullPointerException.class, () -> new CarApplication(state).saveSortedCars(null));
    }

    // IOException передаётся вызывающему коду без обёртки.
    @Test
    void savingPropagatesOriginalIOException() {
        AppState state = new AppState();
        Car vehicle = car(150, "Toyota", 2020);
        state.loadCars(cars(vehicle));
        state.setSortedCars(cars(vehicle));
        IOException expected = new IOException("Ошибка записи");

        IOException actual = assertThrows(
                IOException.class,
                () -> new CarApplication(state).saveSortedCars(text -> {
                    throw expected;
                }));

        assertSame(expected, actual);
    }

    // RuntimeException передаётся вызывающему коду без обёртки.
    @Test
    void savingPropagatesOriginalRuntimeException() {
        AppState state = new AppState();
        Car vehicle = car(150, "Toyota", 2020);
        state.loadCars(cars(vehicle));
        state.setSortedCars(cars(vehicle));
        IllegalStateException expected = new IllegalStateException("Сбой исполнителя записи");

        IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> new CarApplication(state).saveSortedCars(text -> {
                    throw expected;
                }));

        assertSame(expected, actual);
    }

    // Ошибка записи не изменяет исходные данные, сортировку и результат подсчёта.
    @Test
    void failedSavingPreservesAppState() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(200, "BMW", 2022);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(second, first));
        state.setMatchCount(1);
        IOException expected = new IOException("Ошибка записи");

        assertThrows(
                IOException.class,
                () -> new CarApplication(state).saveSortedCars(text -> {
                    throw expected;
                }));

        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(second, state.getLoadedCars().orElseThrow().get(1));
        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
        assertEquals(first, state.getSortedCars().orElseThrow().get(1));
        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Успешная передача текста также оставляет состояние приложения неизменным.
    @Test
    void successfulSavingPreservesAppState() throws IOException {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(200, "BMW", 2022);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(second, first));
        state.setMatchCount(1);

        new CarApplication(state).saveSortedCars(text -> {});

        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(second, state.getLoadedCars().orElseThrow().get(1));
        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
        assertEquals(first, state.getSortedCars().orElseThrow().get(1));
        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // При неизменном состоянии повторные сохранения передают одинаковый текст.
    @Test
    void repeatedSavingProducesIdenticalContent() throws IOException {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(200, "BMW", 2022);
        state.loadCars(cars(first, second));
        state.setSortedCars(cars(second, first));
        AtomicReference<String> firstText = new AtomicReference<>();
        AtomicReference<String> secondText = new AtomicReference<>();
        CarApplication application = new CarApplication(state);

        application.saveSortedCars(firstText::set);
        application.saveSortedCars(secondText::set);

        assertEquals(firstText.get(), secondText.get());
    }

    // Журнал содержит начало, успешное завершение и исходную ошибку записи.
    @Test
    void savingLogsStartSuccessAndFailure() throws Exception {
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
            AppState state = new AppState();
            Car vehicle = car(150, "Toyota", 2020);
            state.loadCars(cars(vehicle));
            state.setSortedCars(cars(vehicle));
            CarApplication application = new CarApplication(state);
            application.saveSortedCars(text -> {});
            IOException failure = new IOException("Ошибка журналируемой записи");
            assertThrows(
                    IOException.class,
                    () -> application.saveSortedCars(text -> {
                        throw failure;
                    }));
            handler.flush();
            String log = output.toString(StandardCharsets.UTF_8);

            assertTrue(log.contains("Начало сохранения результата сортировки. Количество записей: 1"));
            assertTrue(log.contains("Результат сортировки сохранён. Количество записей: 1; длительность:"));
            assertTrue(log.contains("Ошибка сохранения результата сортировки"));
            assertTrue(log.contains("Ошибка журналируемой записи"));
            assertSame(failure, loggedFailure.get());
        } finally {
            logger.removeHandler(handler);
            logger.setLevel(originalLevel);
            logger.setUseParentHandlers(originalUseParentHandlers);
            handler.close();
        }
    }
}
