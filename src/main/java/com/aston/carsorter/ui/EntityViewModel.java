package com.aston.carsorter.ui;

import com.aston.carsorter.application.ItemService;
import com.aston.carsorter.application.SortDirection;
import com.aston.carsorter.application.SortOptions;
import com.aston.carsorter.application.SortRequest;
import com.aston.carsorter.application.port.LineError;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.application.port.LoadResult;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.field.NumericField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.sorting.SortAlgorithm;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class EntityViewModel<T> {

    static final String READY = "Готово";
    static final int DEFAULT_COUNT = 20;
    private static final int LISTED_ERROR_LINES = 10;

    private final ItemService<T> service;
    private final SortOptions<T> options;
    private final Executor background;
    private final Executor ui;

    private final ObservableList<T> items = FXCollections.observableList(new CustomList<>());
    private final ObservableList<T> readOnlyItems = FXCollections.unmodifiableObservableList(items);
    private final ObjectProperty<InputKind> inputKind = new SimpleObjectProperty<>(InputKind.GENERATED);
    private final IntegerProperty count = new SimpleIntegerProperty(DEFAULT_COUNT);
    private final ObjectProperty<Path> file = new SimpleObjectProperty<>();
    private final StringProperty manualText = new SimpleStringProperty("");
    private final ObjectProperty<SortField<T>> sortField;
    private final ObjectProperty<SortDirection> direction = new SimpleObjectProperty<>(SortDirection.ASCENDING);
    private final ObjectProperty<SortAlgorithm> algorithm = new SimpleObjectProperty<>(SortAlgorithm.BUBBLE);
    private final BooleanProperty evenOnly = new SimpleBooleanProperty(false);
    private final ObjectProperty<T> target = new SimpleObjectProperty<>();
    private final ObjectProperty<SortField<T>> matchField;
    private final BooleanBinding evenOnlyAvailable;
    private final ReadOnlyBooleanWrapper sorted = new ReadOnlyBooleanWrapper(false);
    private final ObjectProperty<CountResult<T>> lastCount = new SimpleObjectProperty<>();
    private final ReadOnlyStringWrapper status = new ReadOnlyStringWrapper(READY);
    private final ReadOnlyBooleanWrapper busy = new ReadOnlyBooleanWrapper(false);
    private final BooleanBinding canLoad;
    private final BooleanBinding canSort;
    private final BooleanBinding canSave;
    private final BooleanBinding canCount;
    private final BooleanBinding canSaveCount;

    public EntityViewModel(ItemService<T> service, SortOptions<T> options, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.options = Objects.requireNonNull(options, "options");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
        sortField = new SimpleObjectProperty<>(options.defaultField());
        matchField = new SimpleObjectProperty<>(options.defaultField());
        evenOnlyAvailable = Bindings.createBooleanBinding(() -> sortField.get() instanceof NumericField<T>, sortField);
        evenOnlyAvailable.addListener((observable, wasAvailable, available) -> {
            if (!available) {
                evenOnly.set(false);
            }
        });
        canLoad = busy.not().and(Bindings.createBooleanBinding(this::inputReady, inputKind, file, manualText));
        canSort = busy.not()
                .and(Bindings.isNotEmpty(items))
                .and(sortField.isNotNull())
                .and(direction.isNotNull())
                .and(algorithm.isNotNull());
        canSave = sorted.and(busy.not());
        canCount = busy.not().and(target.isNotNull()).and(matchField.isNotNull());
        canSaveCount = busy.not().and(lastCount.isNotNull());
    }

    public void load() {
        if (!canLoad.get()) {
            return;
        }
        LoadRequest request;
        try {
            request = loadRequest();
        } catch (IllegalArgumentException e) {
            status.set(e.getMessage());
            return;
        }
        int length = count.get();
        run(() -> loaded(service.load(request), length), result -> {
            items.setAll(result.taken());
            sorted.set(false);
            lastCount.set(null);
            status.set(loadMessage(result));
        });
    }

    public void sort() {
        if (!canSort.get()) {
            return;
        }
        List<T> snapshot = new CustomList<>(items);
        SortRequest<T> request = new SortRequest<>(
                sortField.get(), direction.get(), algorithm.get(), evenOnly.get() && evenOnlyAvailable.get());
        run(() -> service.sort(snapshot, request), result -> {
            items.setAll(result);
            sorted.set(true);
            status.set("Отсортировано: " + result.size());
        });
    }

    public void save() {
        if (!canSave.get()) {
            return;
        }
        List<T> snapshot = new CustomList<>(items);
        run(
                () -> {
                    service.save(snapshot);
                    return snapshot.size();
                },
                saved -> status.set("Дописано в файл: " + saved));
    }

    public void countOccurrences() {
        if (!canCount.get()) {
            return;
        }
        List<T> snapshot = new CustomList<>(items);
        T element = target.get();
        SortField<T> field = matchField.get();
        run(() -> service.count(snapshot, element, field), found -> {
            lastCount.set(new CountResult<>(element, found, snapshot.size()));
            status.set("Найдено вхождений: " + found + " из " + snapshot.size());
        });
    }

    public void saveCount() {
        if (!canSaveCount.get()) {
            return;
        }
        CountResult<T> result = lastCount.get();
        run(
                () -> {
                    service.saveCount(result.element(), result.found(), result.total());
                    return result.found();
                },
                found -> status.set("Результат подсчёта дописан в файл: " + found));
    }

    public SortOptions<T> options() {
        return options;
    }

    public ObservableList<T> items() {
        return readOnlyItems;
    }

    public ObjectProperty<InputKind> inputKindProperty() {
        return inputKind;
    }

    public IntegerProperty countProperty() {
        return count;
    }

    public ObjectProperty<Path> fileProperty() {
        return file;
    }

    public StringProperty manualTextProperty() {
        return manualText;
    }

    public ObjectProperty<SortField<T>> sortFieldProperty() {
        return sortField;
    }

    public ObjectProperty<SortDirection> directionProperty() {
        return direction;
    }

    public ObjectProperty<SortAlgorithm> algorithmProperty() {
        return algorithm;
    }

    public BooleanProperty evenOnlyProperty() {
        return evenOnly;
    }

    public ObjectProperty<T> targetProperty() {
        return target;
    }

    public ObjectProperty<SortField<T>> matchFieldProperty() {
        return matchField;
    }

    public BooleanBinding evenOnlyAvailable() {
        return evenOnlyAvailable;
    }

    public ReadOnlyBooleanProperty sortedProperty() {
        return sorted.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty statusProperty() {
        return status.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty busyProperty() {
        return busy.getReadOnlyProperty();
    }

    public BooleanBinding canLoad() {
        return canLoad;
    }

    public BooleanBinding canSort() {
        return canSort;
    }

    public BooleanBinding canSave() {
        return canSave;
    }

    public BooleanBinding canCount() {
        return canCount;
    }

    public BooleanBinding canSaveCount() {
        return canSaveCount;
    }

    private boolean inputReady() {
        return switch (inputKind.get()) {
            case FILE -> file.get() != null;
            case GENERATED -> true;
            case MANUAL -> manualText.get() != null && !manualText.get().isBlank();
            case null -> false;
        };
    }

    private LoadRequest loadRequest() {
        return switch (inputKind.get()) {
            case FILE -> new LoadRequest.FromFile(file.get());
            case GENERATED -> new LoadRequest.Generated(count.get());
            case MANUAL -> new LoadRequest.Manual(manualText.get());
        };
    }

    private Loaded<T> loaded(LoadResult<T> result, int length) {
        return new Loaded<>(result, service.limit(result.items(), length));
    }

    private <R> void run(Supplier<R> task, Consumer<R> onSuccess) {
        busy.set(true);
        status.set("Выполняется…");
        try {
            background.execute(() -> {
                try {
                    R result = task.get();
                    ui.execute(() -> finish(() -> onSuccess.accept(result)));
                } catch (RuntimeException e) {
                    ui.execute(() -> finish(() -> status.set(messageOf(e))));
                }
            });
        } catch (RejectedExecutionException e) {
            finish(() -> status.set("Фоновые операции остановлены"));
        }
    }

    private void finish(Runnable update) {
        try {
            update.run();
        } finally {
            busy.set(false);
        }
    }

    private static String messageOf(RuntimeException e) {
        String message = e.getMessage();
        return message == null || message.isBlank() ? "Ошибка: " + e.getClass().getSimpleName() : message;
    }

    private static String loadMessage(Loaded<?> loadedResult) {
        LoadResult<?> result = loadedResult.result();
        int loaded = loadedResult.taken().size();
        String taken = loaded < result.items().size() ? " (из " + result.items().size() + ")" : "";
        List<LineError> errors = result.errors();
        if (errors.isEmpty()) {
            return "Загружено: " + loaded + taken;
        }
        StringJoiner lines = new StringJoiner(", ");
        errors.stream().limit(LISTED_ERROR_LINES).forEach(error -> lines.add(String.valueOf(error.line())));
        String more = errors.size() > LISTED_ERROR_LINES ? ", …" : "";
        String noun = errors.size() == 1 ? "строка " : "строки ";
        LineError first = errors.getFirst();
        return "Загружено " + loaded + taken + ", пропущено " + errors.size() + ": " + noun + lines + more + ". Строка "
                + first.line() + ": " + first.message();
    }

    private record Loaded<T>(LoadResult<T> result, List<T> taken) {}

    private record CountResult<T>(T element, int found, int total) {}
}
