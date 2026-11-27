package com.aston.carsorter.sorting;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.aston.carsorter.collection.CustomList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class EvenOnlySorterTest {

    @Test
    void sortsEvenValuesAndKeepsOddOnesInPlace() {
        List<Integer> items = new CustomList<>(List.of(5, 8, 3, 2, 7, 4, 1, 6));
        new EvenOnlySorter<>(List::sort, Integer::intValue).sort(items, Comparator.naturalOrder());

        assertEquals(List.of(5, 2, 3, 4, 7, 6, 1, 8), items);
    }

    @Test
    void appliesDescendingOrder() {
        List<Integer> items = new CustomList<>(List.of(5, 8, 3, 2, 7, 4, 1, 6));
        new EvenOnlySorter<>(List::sort, Integer::intValue).sort(items, Comparator.reverseOrder());

        assertEquals(List.of(5, 8, 3, 6, 7, 4, 1, 2), items);
    }

    @Test
    void treatsNegativeValuesByParity() {
        List<Integer> items = new CustomList<>(List.of(-3, 4, -4, 1));
        new EvenOnlySorter<>(List::sort, Integer::intValue).sort(items, Comparator.naturalOrder());

        assertEquals(List.of(-3, -4, 4, 1), items);
    }

    @ParameterizedTest
    @EnumSource(SortAlgorithm.class)
    void matchesReferenceForEveryAlgorithm(SortAlgorithm algorithm) {
        Random random = new Random(11);
        List<Integer> source = new CustomList<>();
        for (int i = 0; i < 500; i++) {
            source.add(random.nextInt(-50, 50));
        }
        List<Integer> expected = new CustomList<>(source);
        new EvenOnlySorter<>(List::sort, Integer::intValue).sort(expected, Comparator.reverseOrder());
        List<Integer> actual = new CustomList<>(source);
        new EvenOnlySorter<>(algorithm.sorter(), Integer::intValue).sort(actual, Comparator.reverseOrder());

        assertEquals(expected, actual);
        for (int i = 0; i < source.size(); i++) {
            if (source.get(i) % 2 != 0) {
                assertEquals(source.get(i), actual.get(i));
            }
        }
    }
}
