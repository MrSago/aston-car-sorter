package com.aston.carsorter.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.aston.carsorter.application.port.DataLoadException;
import com.aston.carsorter.application.port.DataSaveException;
import com.aston.carsorter.application.port.ItemSink;
import com.aston.carsorter.application.port.ItemSource;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.application.port.LoadResult;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.counting.ParallelCounter;
import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class ItemServiceTest {
    private static final ItemSource<Car> EMPTY_SOURCE = request -> new LoadResult<>(List.of(), List.of());
    private static final ItemSink<Car> EMPTY_SINK = items -> {};

    @Test
    void requiresAllConstructorDependencies() {
        ParallelCounter counter = new ParallelCounter(1);
        assertEquals(
                "source",
                assertThrows(NullPointerException.class, () -> new ItemService<>(null, EMPTY_SINK, counter))
                        .getMessage());
        assertEquals(
                "sink",
                assertThrows(NullPointerException.class, () -> new ItemService<>(EMPTY_SOURCE, null, counter))
                        .getMessage());
        assertEquals(
                "counter",
                assertThrows(NullPointerException.class, () -> new ItemService<>(EMPTY_SOURCE, EMPTY_SINK, null))
                        .getMessage());
    }

    @Test
    void loadReturnsSameResultAndPassesRequest() {
        Car car = new Car("Audi", 200, 2010);
        LoadResult<Car> result = new LoadResult<>(List.of(car), List.of());
        AtomicReference<LoadRequest> received = new AtomicReference<>();
        ItemService<Car> service = new ItemService<>(
                request -> {
                    received.set(request);
                    return result;
                },
                EMPTY_SINK,
                new ParallelCounter(1));
        LoadRequest request = new LoadRequest.Generated(100_000);

        assertSame(result, service.load(request));
        assertSame(request, received.get());
    }

    @Test
    void loadPropagatesOriginalSourceException() {
        DataLoadException original = new DataLoadException("источник недоступен");
        ItemService<Car> service = new ItemService<>(
                request -> {
                    throw original;
                },
                EMPTY_SINK,
                new ParallelCounter(1));

        assertSame(
                original,
                assertThrows(DataLoadException.class, () -> service.load(new LoadRequest.Manual("Audi;200;2010"))));
    }

    @Test
    void sortsPowerDescendingWithEveryExistingAlgorithmWithoutChangingInput() {
        Car low = new Car("Audi", 100, 2010);
        Car high = new Car("BMW", 300, 2020);
        Car middle = new Car("Kia", 200, 2015);
        List<Car> items = List.of(low, high, middle);
        ItemService<Car> service = service();

        for (SortAlgorithm algorithm : SortAlgorithm.values()) {
            List<Car> sorted = service.sort(
                    items, new SortRequest<>(CarNumericField.POWER, SortDirection.DESCENDING, algorithm, false));
            assertEquals(List.of(high, middle, low), sorted, algorithm.name());
            assertInstanceOf(CustomList.class, sorted);
            assertNotSame(items, sorted);
            assertEquals(List.of(low, high, middle), items);
        }
    }

    @Test
    void sortsByAllAvailableCarFieldsAndDirections() {
        Car audiOld = new Car("Audi", 200, 2001);
        Car audiNew = new Car("Audi", 100, 2020);
        Car bmw = new Car("BMW", 300, 2010);
        List<Car> items = List.of(bmw, audiNew, audiOld);
        ItemService<Car> service = service();
        SortAlgorithm algorithm = SortAlgorithm.values()[0];

        assertEquals(
                List.of(audiNew, audiOld, bmw),
                service.sort(
                        items, new SortRequest<>(CarNumericField.POWER, SortDirection.ASCENDING, algorithm, false)));
        assertEquals(
                List.of(bmw, audiNew, audiOld),
                service.sort(items, new SortRequest<>(CarSortField.MODEL, SortDirection.DESCENDING, algorithm, false)));
        assertEquals(
                List.of(audiOld, bmw, audiNew),
                service.sort(
                        items, new SortRequest<>(CarNumericField.YEAR, SortDirection.ASCENDING, algorithm, false)));
        assertEquals(
                List.of(audiNew, audiOld, bmw),
                service.sort(items, new SortRequest<>(CarSortField.ALL, SortDirection.ASCENDING, algorithm, false)));
        assertEquals(List.of(bmw, audiNew, audiOld), items);
    }

    @Test
    void evenOnlySortKeepsOddElementsInOriginalPositions() {
        Car first = new Car("A", 200, 2010);
        Car odd = new Car("B", 151, 2011);
        Car last = new Car("C", 100, 2012);
        List<Car> items = List.of(first, odd, last);

        for (SortAlgorithm algorithm : SortAlgorithm.values()) {
            assertEquals(
                    List.of(last, odd, first),
                    service()
                            .sort(
                                    items,
                                    new SortRequest<>(
                                            CarNumericField.POWER, SortDirection.ASCENDING, algorithm, true)));
            assertEquals(
                    items,
                    service()
                            .sort(
                                    items,
                                    new SortRequest<>(
                                            CarNumericField.POWER, SortDirection.DESCENDING, algorithm, true)));
        }
        assertEquals(List.of(first, odd, last), items);
    }

    @Test
    void countAllUsesFullNaturalOrderComparison() {
        Car a = new Car("Audi", 151, 2010);
        Car copy = new Car("Audi", 151, 2010);
        Car b = new Car("BMW", 300, 2020);
        Car c = new Car("Audi", 300, 2001);
        ItemService<Car> service = service();
        List<Car> items = List.of(a, b, copy, c, a);

        assertEquals(3, service.count(items, copy, CarSortField.ALL));
        assertEquals(0, service.count(items, new Car("Kia", 100, 2015), CarSortField.ALL));
        assertEquals(List.of(a, b, copy, c, a), items);
    }

    @Test
    void countUsesOnlySelectedField() {
        Car audi = new Car("Audi", 151, 2010);
        Car bmw = new Car("BMW", 300, 2020);
        Car anotherAudi = new Car("Audi", 300, 2001);
        Car kia = new Car("Kia", 120, 2015);
        ItemService<Car> service = service();
        List<Car> items = List.of(audi, bmw, anotherAudi, kia);

        assertEquals(2, service.count(items, audi, CarSortField.MODEL));
        assertEquals(2, service.count(items, bmw, CarNumericField.POWER));
        assertEquals(1, service.count(items, audi, CarNumericField.YEAR));
        assertEquals(0, service.count(items, new Car("Ford", 500, 1990), CarSortField.MODEL));
    }

    @Test
    void countRequiresElement() {
        assertEquals(
                "element",
                assertThrows(NullPointerException.class, () -> service().count(List.of(), null, CarSortField.ALL))
                        .getMessage());
    }

    @Test
    void savePassesSameListInstance() {
        AtomicReference<List<Car>> received = new AtomicReference<>();
        ItemService<Car> service = new ItemService<>(EMPTY_SOURCE, received::set, new ParallelCounter(1));
        List<Car> items = List.of(new Car("Audi", 200, 2010));

        service.save(items);

        assertSame(items, received.get());
    }

    @Test
    void savePropagatesOriginalSinkException() {
        DataSaveException original = new DataSaveException("приёмник недоступен", new Exception());
        ItemService<Car> service = new ItemService<>(
                EMPTY_SOURCE,
                items -> {
                    throw original;
                },
                new ParallelCounter(1));

        assertSame(original, assertThrows(DataSaveException.class, () -> service.save(List.of())));
    }

    @Test
    void countPrintsResultToConsole() {
        Car audi = new Car("Audi", 151, 2010);
        List<String> console = new CustomList<>();
        ItemService<Car> service =
                new ItemService<>(EMPTY_SOURCE, EMPTY_SINK, items -> {}, new ParallelCounter(2), console::add);

        assertEquals(2, service.count(List.of(audi, audi, new Car("BMW", 300, 2020)), audi, CarSortField.ALL));
        assertEquals(List.of("вхождений элемента " + audi + ": 2 из 3"), console);
    }

    @Test
    void saveCountAppendsReportLine() {
        Car audi = new Car("Audi", 151, 2010);
        List<List<String>> reports = new CustomList<>();
        ItemService<Car> service =
                new ItemService<>(EMPTY_SOURCE, EMPTY_SINK, reports::add, new ParallelCounter(1), line -> {});

        service.saveCount(audi, 2, 3);

        assertEquals(List.of(List.of("вхождений элемента " + audi + ": 2 из 3")), reports);
    }

    @Test
    void saveCountFailsWithoutReportSink() {
        assertEquals(
                "файл для результатов подсчёта не задан",
                assertThrows(DataSaveException.class, () -> service().saveCount(new Car("Audi", 151, 2010), 1, 1))
                        .getMessage());
    }

    @Test
    void limitTakesFirstItemsWithoutChangingInput() {
        Car a = new Car("Audi", 151, 2010);
        Car b = new Car("BMW", 300, 2020);
        Car c = new Car("Kia", 120, 2015);
        List<Car> items = List.of(a, b, c);

        assertEquals(List.of(a, b), service().limit(items, 2));
        assertEquals(List.of(a, b, c), service().limit(items, 10));
        assertEquals(List.of(a, b, c), items);
        assertThrows(IllegalArgumentException.class, () -> service().limit(items, 0));
    }

    private static ItemService<Car> service() {
        return new ItemService<>(EMPTY_SOURCE, EMPTY_SINK, new ParallelCounter(3));
    }
}
