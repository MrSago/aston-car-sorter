package com.aston.carsorter.application;

import com.aston.carsorter.application.port.DataLoadException;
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

public final class ItemService<T> {

    private final ItemSource<T> source;
    private final ItemSink<T> sink;
    private final ParallelCounter counter;

    public ItemService(ItemSource<T> source, ItemSink<T> sink, ParallelCounter counter) {
        this.source = Objects.requireNonNull(source, "source");
        this.sink = Objects.requireNonNull(sink, "sink");
        this.counter = Objects.requireNonNull(counter, "counter");
    }

    public LoadResult<T> load(LoadRequest request) {
        LoadResult<T> result = source.load(request);
        if (result.items().size() > LoadRequest.MAX_ITEMS) {
            throw new DataLoadException("Больше " + LoadRequest.MAX_ITEMS + " элементов: "
                    + result.items().size());
        }
        return result;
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
        return counter.countMatching(items, item -> order.compare(item, element) == 0);
    }

    public void save(List<T> items) {
        sink.append(items);
    }
}
