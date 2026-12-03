package com.aston.carsorter.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.application.ItemService;
import com.aston.carsorter.application.SortDirection;
import com.aston.carsorter.application.SortOptions;
import com.aston.carsorter.application.port.DataLoadException;
import com.aston.carsorter.application.port.LineError;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.application.port.LoadResult;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.counting.ParallelCounter;
import com.aston.carsorter.domain.car.Car;
import com.aston.carsorter.domain.car.CarNumericField;
import com.aston.carsorter.domain.car.CarSortField;
import com.aston.carsorter.domain.field.SortField;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.Test;

class EntityViewModelTest {

    private static final Car A = new Car("Audi", 151, 2010);
    private static final Car B = new Car("BMW", 300, 2020);
    private static final Car C = new Car("Kia", 120, 2015);
    private static final Executor DIRECT = Runnable::run;

    private final List<LoadRequest> requests = new CustomList<>();
    private final List<List<Car>> saved = new CustomList<>();
    private final List<List<String>> reports = new CustomList<>();
    private LoadResult<Car> nextResult = new LoadResult<>(List.of(B, C, A), List.of());
    private RuntimeException nextFailure;

    private EntityViewModel<Car> viewModel(Executor background) {
        ItemService<Car> service = new ItemService<>(
                request -> {
                    requests.add(request);
                    if (nextFailure != null) {
                        throw nextFailure;
                    }
                    return nextResult;
                },
                saved::add,
                reports::add,
                new ParallelCounter(2),
                line -> {});
        List<SortField<Car>> fields = new CustomList<>();
        Collections.addAll(fields, CarSortField.values());
        Collections.addAll(fields, CarNumericField.values());
        return new EntityViewModel<>(service, new SortOptions<>(fields, CarSortField.ALL), background, DIRECT);
    }

    @Test
    void startsWithDefaults() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);

        assertEquals(CarSortField.ALL, viewModel.sortFieldProperty().get());
        assertEquals(InputKind.GENERATED, viewModel.inputKindProperty().get());
        assertEquals(EntityViewModel.READY, viewModel.statusProperty().get());
        assertTrue(viewModel.canLoad().get());
        assertFalse(viewModel.canSort().get());
        assertFalse(viewModel.canSave().get());
        assertFalse(viewModel.evenOnlyAvailable().get());
        assertEquals(CarSortField.ALL, viewModel.matchFieldProperty().get());
        assertFalse(viewModel.canCount().get());
    }

    @Test
    void loadsGeneratedItems() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.countProperty().set(3);

        viewModel.load();

        assertEquals(List.of(new LoadRequest.Generated(3)), requests);
        assertEquals(List.of(B, C, A), viewModel.items());
        assertEquals("Загружено: 3", viewModel.statusProperty().get());
        assertFalse(viewModel.busyProperty().get());
        assertTrue(viewModel.canSort().get());
    }

    @Test
    void sortsAndEnablesSavingUntilNextLoad() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.load();
        viewModel.sortFieldProperty().set(CarNumericField.POWER);
        viewModel.directionProperty().set(SortDirection.DESCENDING);

        viewModel.sort();

        assertEquals(List.of(B, A, C), viewModel.items());
        assertTrue(viewModel.sortedProperty().get());
        assertTrue(viewModel.canSave().get());

        viewModel.save();

        assertEquals(List.of(List.of(B, A, C)), saved);
        assertEquals("Дописано в файл: 3", viewModel.statusProperty().get());

        viewModel.load();

        assertFalse(viewModel.canSave().get());
    }

    @Test
    void evenOnlyIsAvailableOnlyForNumericFields() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.sortFieldProperty().set(CarNumericField.POWER);
        viewModel.evenOnlyProperty().set(true);

        assertTrue(viewModel.evenOnlyAvailable().get());

        viewModel.sortFieldProperty().set(CarSortField.MODEL);

        assertFalse(viewModel.evenOnlyAvailable().get());
        assertFalse(viewModel.evenOnlyProperty().get());
    }

    @Test
    void countsOccurrencesOfSelectedElement() {
        Car otherKia = new Car("Kia", 300, 2001);
        nextResult = new LoadResult<>(List.of(A, C, otherKia, C), List.of());
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.load();
        viewModel.targetProperty().set(C);

        assertTrue(viewModel.canCount().get());

        viewModel.countOccurrences();

        assertEquals("Найдено вхождений: 2 из 4", viewModel.statusProperty().get());

        viewModel.matchFieldProperty().set(CarSortField.MODEL);
        viewModel.countOccurrences();

        assertEquals("Найдено вхождений: 3 из 4", viewModel.statusProperty().get());
        assertEquals(List.of(A, C, otherKia, C), viewModel.items());
    }

    @Test
    void countingNeedsSelectedElementAndIdleState() {
        List<Runnable> queued = new CustomList<>();
        EntityViewModel<Car> viewModel = viewModel(queued::add);

        viewModel.countOccurrences();

        assertTrue(queued.isEmpty());

        viewModel.targetProperty().set(A);
        viewModel.load();

        assertFalse(viewModel.canCount().get());
    }

    @Test
    void reportsSkippedLines() {
        nextResult = new LoadResult<>(List.of(A), List.of(new LineError(2, "плохо"), new LineError(5, "тоже")));
        EntityViewModel<Car> viewModel = viewModel(DIRECT);

        viewModel.load();

        assertEquals(
                "Загружено 1, пропущено 2: строки 2, 5. Строка 2: плохо",
                viewModel.statusProperty().get());
    }

    @Test
    void keepsItemsWhenLoadFails() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.load();
        nextFailure = new DataLoadException("Файл не найден: x");

        viewModel.load();

        assertEquals(List.of(B, C, A), viewModel.items());
        assertEquals("Файл не найден: x", viewModel.statusProperty().get());
        assertFalse(viewModel.busyProperty().get());
    }

    @Test
    void requiresFileOrTextForTheirInputKinds() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);

        viewModel.inputKindProperty().set(InputKind.FILE);
        assertFalse(viewModel.canLoad().get());
        viewModel.fileProperty().set(Path.of("cars.txt"));
        assertTrue(viewModel.canLoad().get());

        viewModel.inputKindProperty().set(InputKind.MANUAL);
        viewModel.manualTextProperty().set("  ");
        assertFalse(viewModel.canLoad().get());
        viewModel.manualTextProperty().set("Audi;151;2010");
        assertTrue(viewModel.canLoad().get());

        viewModel.load();

        assertEquals(List.of(new LoadRequest.Manual("Audi;151;2010")), requests);
    }

    @Test
    void takesFirstItemsUpToChosenLength() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.inputKindProperty().set(InputKind.MANUAL);
        viewModel.manualTextProperty().set("cars");
        viewModel.countProperty().set(2);

        viewModel.load();

        assertEquals(List.of(B, C), viewModel.items());
        assertEquals("Загружено: 2 (из 3)", viewModel.statusProperty().get());
    }

    @Test
    void savesCountResultAfterCounting() {
        EntityViewModel<Car> viewModel = viewModel(DIRECT);
        viewModel.load();
        viewModel.targetProperty().set(C);

        assertFalse(viewModel.canSaveCount().get());

        viewModel.countOccurrences();

        assertTrue(viewModel.canSaveCount().get());

        viewModel.saveCount();

        assertEquals(List.of(List.of("вхождений элемента " + C + ": 1 из 3")), reports);
        assertEquals(
                "Результат подсчёта дописан в файл: 1",
                viewModel.statusProperty().get());

        viewModel.load();

        assertFalse(viewModel.canSaveCount().get());
    }

    @Test
    void staysBusyUntilBackgroundWorkFinishes() {
        List<Runnable> queued = new CustomList<>();
        EntityViewModel<Car> viewModel = viewModel(queued::add);

        viewModel.load();

        assertTrue(viewModel.busyProperty().get());
        assertFalse(viewModel.canLoad().get());

        queued.getFirst().run();

        assertFalse(viewModel.busyProperty().get());
        assertEquals(3, viewModel.items().size());
    }

    @Test
    void recoversWhenBackgroundExecutorIsStopped() {
        EntityViewModel<Car> viewModel = viewModel(task -> {
            throw new RejectedExecutionException();
        });

        viewModel.load();

        assertFalse(viewModel.busyProperty().get());
        assertEquals("Фоновые операции остановлены", viewModel.statusProperty().get());
    }
}
