package com.aston.carsorter.collection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class CustomListTest {

    @Test
    void addsGetsSetsAndRemoves() {
        List<String> list = new CustomList<>();
        list.add("b");
        list.add(0, "a");
        list.add("c");

        assertEquals("b", list.set(1, "B"));
        assertEquals("a", list.remove(0));
        assertEquals(List.of("B", "c"), list);
        assertEquals(2, list.size());
    }

    @Test
    void growsBeyondInitialCapacity() {
        List<Integer> list = new CustomList<>();
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }

        assertEquals(1000, list.size());
        assertEquals(999, list.get(999));
    }

    @Test
    void rejectsIndexesOutOfBounds() {
        List<String> list = new CustomList<>(List.of("a"));

        assertThrows(IndexOutOfBoundsException.class, () -> {
            list.get(1);
        });
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, "x"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(2, "x"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(1));
    }

    @Test
    void copiesSourceCollection() {
        List<String> source = new ArrayList<>(List.of("a", "b"));
        List<String> copy = new CustomList<>(source);
        source.set(0, "changed");

        assertEquals(List.of("a", "b"), copy);
    }

    @Test
    void clearsAndAcceptsNewElements() {
        List<String> list = new CustomList<>(List.of("a", "b", "c"));
        list.clear();
        list.add("d");

        assertEquals(List.of("d"), list);
    }

    @Test
    void removesRangeThroughSubList() {
        List<Integer> list = new CustomList<>(List.of(0, 1, 2, 3, 4, 5));
        list.subList(1, 4).clear();

        assertEquals(List.of(0, 4, 5), list);
    }

    @Test
    void supportsListSort() {
        List<Integer> list = new CustomList<>(List.of(3, 1, 2));
        list.sort(Comparator.naturalOrder());

        assertEquals(List.of(1, 2, 3), list);
    }

    @Test
    void iteratorFailsAfterStructuralModification() {
        List<String> list = new CustomList<>(List.of("a", "b"));
        Iterator<String> iterator = list.iterator();
        list.add("c");

        assertThrows(ConcurrentModificationException.class, iterator::next);
    }

    @Test
    void behavesLikeArrayListOnRandomOperations() {
        Random random = new Random(7);
        List<Integer> expected = new ArrayList<>();
        List<Integer> actual = new CustomList<>();
        for (int step = 0; step < 5000; step++) {
            int operation = random.nextInt(10);
            int value = random.nextInt(100);
            if (operation < 4 || expected.isEmpty()) {
                expected.add(value);
                actual.add(value);
            } else if (operation < 6) {
                int index = random.nextInt(expected.size() + 1);
                expected.add(index, value);
                actual.add(index, value);
            } else if (operation < 8) {
                int index = random.nextInt(expected.size());
                assertEquals(expected.remove(index), actual.remove(index));
            } else if (operation < 9) {
                int index = random.nextInt(expected.size());
                assertEquals(expected.set(index, value), actual.set(index, value));
            } else {
                int from = random.nextInt(expected.size());
                int to = from + random.nextInt(expected.size() - from + 1);
                expected.subList(from, to).clear();
                actual.subList(from, to).clear();
            }
            assertEquals(expected, actual);
        }
        assertTrue(!actual.isEmpty());
    }
}
