package com.aston.carsorter.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.model.Car;
import org.junit.jupiter.api.Test;

class AppStateTest {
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

    // До загрузки исходных данных результаты отсутствуют, записывать их запрещено.
    @Test
    void startsWithoutDataOrResults() {
        AppState state = new AppState();

        assertTrue(state.getLoadedCars().isEmpty());
        assertTrue(state.getSortedCars().isEmpty());
        assertFalse(state.getMatchCount().isPresent());
        assertThrows(IllegalStateException.class, () -> state.setSortedCars(cars()));
        assertThrows(IllegalStateException.class, () -> state.setMatchCount(0));
    }

    // Изменения переданной коллекции после загрузки не меняют сохранённые данные.
    @Test
    void loadKeepsIndependentSourceSnapshot() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        CustomList<Car> input = cars(first);

        state.loadCars(input);
        input.add(second);

        assertEquals(1, state.getLoadedCars().orElseThrow().size());
        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertTrue(state.getSortedCars().isEmpty());
        assertFalse(state.getMatchCount().isPresent());
    }

    // Внешние изменения копий исходных и отсортированных данных не затрагивают AppState.
    @Test
    void sortedResultCannotModifySource() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first, second));
        CustomList<Car> sorted = state.getLoadedCars().orElseThrow();
        sorted.set(0, second);
        sorted.set(1, first);

        state.setSortedCars(sorted);
        sorted.set(0, first);
        state.getSortedCars().orElseThrow().set(0, first);
        state.getLoadedCars().orElseThrow().set(0, second);

        assertEquals(first, state.getLoadedCars().orElseThrow().get(0));
        assertEquals(second, state.getSortedCars().orElseThrow().get(0));
    }

    // Отрицательное количество совпадений отклоняется без потери сохранённого значения.
    @Test
    void storesMatchCount() {
        AppState state = new AppState();
        state.loadCars(cars(car(150, "Toyota", 2020)));

        state.setMatchCount(1);

        assertEquals(1, state.getMatchCount().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> state.setMatchCount(-1));
        assertEquals(1, state.getMatchCount().orElseThrow());
    }

    // Новая загрузка заменяет исходные данные и сбрасывает прежние результаты.
    @Test
    void reloadReplacesSourceAndClearsStaleResults() {
        AppState state = new AppState();
        Car first = car(150, "Toyota", 2020);
        Car second = car(120, "Ford", 2018);
        state.loadCars(cars(first));
        state.setSortedCars(cars(first));
        state.setMatchCount(1);

        state.loadCars(cars(second));

        assertEquals(1, state.getLoadedCars().orElseThrow().size());
        assertEquals(second, state.getLoadedCars().orElseThrow().get(0));
        assertTrue(state.getSortedCars().isEmpty());
        assertFalse(state.getMatchCount().isPresent());
    }

    // Пустая коллекция считается загруженной и также сбрасывает прежние результаты.
    @Test
    void emptyReloadIsStillLoadedAndClearsResults() {
        AppState state = new AppState();
        state.loadCars(cars(car(150, "Toyota", 2020)));
        state.setSortedCars(cars());
        state.setMatchCount(0);

        state.loadCars(cars());

        assertEquals(0, state.getLoadedCars().orElseThrow().size());
        assertTrue(state.getSortedCars().isEmpty());
        assertFalse(state.getMatchCount().isPresent());
    }
}
