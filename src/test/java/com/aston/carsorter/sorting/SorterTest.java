package com.aston.carsorter.sorting;

import static com.aston.carsorter.sorting.SortAlgorithm.QUICK;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SorterTest {

    private static final Comparator<Item> BY_KEY = Comparator.comparingInt(Item::key);

    @ParameterizedTest(name = "{index}: {0}")
    @EnumSource(value = SortAlgorithm.class, names = "QUICK", mode = EnumSource.Mode.EXCLUDE)
    void matchesListSortOnRandomDataWithDuplicates(SortAlgorithm algorithm) {
        Random random = new Random(42);

        for (int size : new int[] {0, 1, 2, 3, 10, 101, 1000}) {
            List<Item> items = randomItems(random, size);

            assertSortedLikeReference(algorithm, items, BY_KEY, "ascending");
            assertSortedLikeReference(algorithm, items, BY_KEY.reversed(), "descending");
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @EnumSource(value = SortAlgorithm.class, names = "QUICK", mode = EnumSource.Mode.EXCLUDE)
    void handlesSortedAndReversedInput(SortAlgorithm algorithm) {
        List<Item> ascending = new CustomList<>();
        for (int i = 0; i < 50; i++) {
            ascending.add(new Item(i / 3, i));
        }
        List<Item> descending = new CustomList<>(ascending);
        descending.sort(BY_KEY.reversed());

        assertSortedLikeReference(algorithm, ascending, BY_KEY, "ascending");
        assertSortedLikeReference(algorithm, descending, BY_KEY, "descending");
    }

    @Test
    void quickSortCorrectlySortsRandomDataWithDuplicates() {
        Random random = new Random(42);

        for (int size : new int[] {0, 1, 2, 3, 10, 101, 1000}) {
            List<Item> items = randomItems(random, size);

            assertQuickSortCorrect(items, BY_KEY, "ascending, size=" + size);
            assertQuickSortCorrect(items, BY_KEY.reversed(), "descending, size=" + size);
        }
    }

    private static void assertSortedLikeReference(
            SortAlgorithm algorithm, List<Item> source, Comparator<Item> order, String orderName) {
        List<Item> expected = new CustomList<>(source);
        expected.sort(order);

        List<Item> actual = new CustomList<>(source);
        algorithm.<Item>sorter().sort(actual, order);

        assertEquals(
                expected,
                actual,
                "Algorithm: " + algorithm
                        + ", size: " + source.size()
                        + ", comparator: " + orderName
                        + ", input: " + source);
    }

    private static void assertQuickSortCorrect(List<Item> source, Comparator<Item> order, String description) {
        List<Item> actual = new CustomList<>(source);
        QUICK.<Item>sorter().sort(actual, order);

        assertEquals(frequencyMap(source), frequencyMap(actual), "QuickSort changed elements: " + description);

        for (int i = 1; i < actual.size(); i++) {
            Item previous = actual.get(i - 1);
            Item current = actual.get(i);

            assertTrue(
                    order.compare(previous, current) <= 0,
                    "QuickSort produced unsorted result: " + description
                            + ", index=" + i
                            + ", previous=" + previous
                            + ", current=" + current
                            + ", result=" + actual);
        }
    }

    private static Map<Item, Integer> frequencyMap(List<Item> items) {
        Map<Item, Integer> frequencies = new HashMap<>();

        for (Item item : items) {
            frequencies.merge(item, 1, Integer::sum);
        }

        return frequencies;
    }

    private static List<Item> randomItems(Random random, int size) {
        List<Item> items = new CustomList<>();
        for (int i = 0; i < size; i++) {
            items.add(new Item(random.nextInt(10), i));
        }
        return items;
    }

    private record Item(int key, int id) {}
}
