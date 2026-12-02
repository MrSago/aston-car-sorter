package com.aston.carsorter.application;

import com.aston.carsorter.application.port.DataLoadException;
import com.aston.carsorter.application.port.DataSaveException;
import com.aston.carsorter.application.port.ItemSink;
import com.aston.carsorter.application.port.ItemSource;
import com.aston.carsorter.application.port.LoadRequest;
import com.aston.carsorter.application.port.LoadResult;
import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.counting.ParallelCounter;
import com.aston.carsorter.domain.field.NumericField;
import com.aston.carsorter.domain.field.SortField;
import com.aston.carsorter.sorting.EvenOnlySorter;
import com.aston.carsorter.sorting.Sorter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public final class ItemService<T> {

    private static final ItemSink<String> NO_REPORTS = lines -> {
        throw new DataSaveException("файл для результатов подсчёта не задан");
    };

    private final ItemSource<T> source;
    private final ItemSink<T> sink;
    private final ItemSink<String> reports;
    private final ParallelCounter counter;
    private final Consumer<String> console;

    public ItemService(ItemSource<T> source, ItemSink<T> sink, ParallelCounter counter) {
        this(source, sink, NO_REPORTS, counter, System.out::println);
    }

    public ItemService(
            ItemSource<T> source,
            ItemSink<T> sink,
            ItemSink<String> reports,
            ParallelCounter counter,
            Consumer<String> console) {
        this.source = Objects.requireNonNull(source, "source");
        this.sink = Objects.requireNonNull(sink, "sink");
        this.reports = Objects.requireNonNull(reports, "reports");
        this.counter = Objects.requireNonNull(counter, "counter");
        this.console = Objects.requireNonNull(console, "console");
    }

    public LoadResult<T> load(LoadRequest request) {
        LoadResult<T> result = source.load(request);
        if (result.items().size() > LoadRequest.MAX_ITEMS) {
            throw new DataLoadException("больше " + LoadRequest.MAX_ITEMS + " элементов: "
                    + result.items().size());
        }
        return result;
    }

    public List<T> limit(List<T> items, int limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("длина должна быть больше 0: " + limit);
        }
        return items.stream().limit(limit).collect(Collectors.toCollection(CustomList::new));
    }

    public List<T> sort(List<T> items, SortRequest<T> request) {
        List<T> sorted = new CustomList<>(items);
        Sorter<T> sorter = request.algorithm().sorter();
        if (request.evenOnly() && request.field() instanceof NumericField<T> numeric) {
            sorter = new EvenOnlySorter<>(sorter, numeric.key());
        }
        Comparator<T> order = request.direction().apply(request.field().comparator());
        sorter.sort(sorted, order);
        return sorted;
    }

    public int count(List<T> items, T element, SortField<T> field) {
        Objects.requireNonNull(element, "element");
        Comparator<T> order = field.comparator();
        int found = counter.countMatching(items, item -> order.compare(item, element) == 0);
        console.accept(countReport(element, found, items.size()));
        return found;
    }

    public void saveCount(T element, int found, int total) {
        Objects.requireNonNull(element, "element");
        reports.append(List.of(countReport(element, found, total)));
    }

    public void save(List<T> items) {
        sink.append(items);
    }

    private static String countReport(Object element, int found, int total) {
        return "вхождений элемента " + element + ": " + found + " из " + total;
    }
}
