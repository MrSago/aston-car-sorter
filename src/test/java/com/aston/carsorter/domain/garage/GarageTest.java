package com.aston.carsorter.domain.garage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.domain.ValidationException;
import com.aston.carsorter.sorting.EvenOnlySorter;
import com.aston.carsorter.sorting.QuickSorter;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class GarageTest {

    private static Garage garage(String address, int area, int capacity) {
        return Garage.builder().address(address).area(area).capacity(capacity).build();
    }

    private static void assertInvalid(String field, String address, int area, int capacity) {
        ValidationException error = assertThrows(ValidationException.class, () -> garage(address, area, capacity));
        assertEquals(field, error.field());
    }

    @Test
    void buildsValidGarage() {
        assertEquals(new Garage("ленина, 1", 40, 2), garage("ленина, 1", 40, 2));
    }

    @Test
    void rejectsInvalidValuesWithFieldName() {
        assertInvalid("address", null, 40, 2);
        assertInvalid("address", " ", 40, 2);
        assertInvalid("address", "A".repeat(101), 40, 2);
        assertInvalid("area", "A", 0, 2);
        assertInvalid("area", "A", 100_001, 2);
        assertInvalid("capacity", "A", 40, 0);
        assertInvalid("capacity", "A", 40, 5001);
    }

    @Test
    void acceptsBoundaryValues() {
        assertEquals(1, garage("A", 1, 1).area());
        assertEquals(5000, garage("A".repeat(100), 100_000, 5000).capacity());
    }

    @Test
    void rejectsInvalidValuesEvenWithoutBuilder() {
        assertThrows(ValidationException.class, () -> new Garage("A", 40, -1));
    }

    @Test
    void ordersNaturallyByAddressAreaAndCapacity() {
        assertTrue(garage("A", 90, 9).compareTo(garage("B", 10, 1)) < 0);
        assertTrue(garage("A", 10, 9).compareTo(garage("A", 20, 1)) < 0);
        assertTrue(garage("A", 10, 1).compareTo(garage("A", 10, 2)) < 0);
        assertEquals(0, garage("A", 10, 1).compareTo(garage("A", 10, 1)));
    }

    @Test
    void fieldsCompareBySingleValue() {
        Garage small = garage("A", 10, 5);
        Garage large = garage("A", 20, 1);

        assertTrue(GarageNumericField.AREA.comparator().compare(small, large) < 0);
        assertTrue(GarageNumericField.CAPACITY.comparator().compare(small, large) > 0);
        assertEquals(0, GarageSortField.ADDRESS.comparator().compare(small, large));
        assertTrue(GarageSortField.ALL.comparator().compare(small, large) < 0);
    }

    @Test
    void evenOnlySortKeepsOddCapacitiesInPlace() {
        List<Garage> garages = new CustomList<>(List.of(garage("A", 10, 8), garage("B", 10, 3), garage("C", 10, 2)));
        Comparator<Garage> order = GarageNumericField.CAPACITY.comparator();

        new EvenOnlySorter<Garage>(new QuickSorter<>(), GarageNumericField.CAPACITY.key()).sort(garages, order);

        assertEquals(List.of(garage("C", 10, 2), garage("B", 10, 3), garage("A", 10, 8)), garages);
    }
}
