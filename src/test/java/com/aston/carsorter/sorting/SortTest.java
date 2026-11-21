package com.aston.carsorter.sorting;

import com.aston.carsorter.collection.CustomList;
import com.aston.carsorter.comporatorRules.CarSortingRules;
import com.aston.carsorter.model.Car;
import com.aston.carsorter.model.CarBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SortTest {

    private CustomList<Car> list;
    private Car nissan, renault, lada, ford, ferrari, cherry;
    private SortStrategy<Car> bubbleSort, quickSort, insertionSort;

    @BeforeEach
    void setUp() {
        list = new CustomList<>();

        bubbleSort = new BubbleSort<>();
        quickSort = new QuickSort<>();
        insertionSort = new InsertionSort<>();

        nissan = new CarBuilder().model("Nissan").power(100).year(2003).build();
        renault = new CarBuilder().model("Renault").power(120).year(2013).build();
        lada = new CarBuilder().model("Lada").power(75).year(1990).build();
        ford = new CarBuilder().model("Ford").power(160).year(2010).build();
        ferrari = new CarBuilder().model("Ferrari").power(150).year(2010).build();
        cherry = new CarBuilder().model("Cherry").power(90).year(2020).build();

        list.add(nissan);
        list.add(renault);
        list.add(lada);
        list.add(ford);
        list.add(ferrari);
        list.add(cherry);
    }

    @Test
    void sortByPower(){
        CustomList<Car> copy1 = list.copy();
        CustomList<Car> copy2 = list.copy();
        CustomList<Car> copy3 = list.copy();
        bubbleSort.sort(copy1, CarSortingRules.BY_POWER);
        quickSort.sort(copy2, CarSortingRules.BY_POWER);
        insertionSort.sort(copy3, CarSortingRules.BY_POWER);

        List<Car> listVer = List.of(lada, cherry, nissan, renault, ferrari, ford);
        assertIterableEquals(listVer, copy1);
        assertIterableEquals(listVer, copy2);
        assertIterableEquals(listVer, copy3);
    }

    @Test
    void sortByModel(){
        CustomList<Car> copy1 = list.copy();
        CustomList<Car> copy2 = list.copy();
        CustomList<Car> copy3 = list.copy();
        bubbleSort.sort(copy1, CarSortingRules.BY_MODEL);
        quickSort.sort(copy2, CarSortingRules.BY_MODEL);
        insertionSort.sort(copy3, CarSortingRules.BY_MODEL);

        List<Car> listVer = List.of(cherry, ferrari, ford, lada, nissan, renault);
        assertIterableEquals(listVer, copy1);
        assertIterableEquals(listVer, copy2);
        assertIterableEquals(listVer, copy3);
    }

    @Test
    void sortByYear(){
        CustomList<Car> copy1 = list.copy();
        CustomList<Car> copy2 = list.copy();
        CustomList<Car> copy3 = list.copy();
        bubbleSort.sort(copy1, CarSortingRules.BY_YEAR);
        quickSort.sort(copy2, CarSortingRules.BY_YEAR);
        insertionSort.sort(copy3, CarSortingRules.BY_YEAR);

        List<Car> listVer = List.of(lada, nissan, ford, ferrari, renault, cherry);
        assertIterableEquals(listVer, copy1);
        assertIterableEquals(listVer, copy2);
        assertIterableEquals(listVer, copy3);
    }

    @Test
    void defaultSort() {
        QuickSort<Car> quickSort = new QuickSort<>();
        Sorter<Car> sorter = Sorter.defaultSorter(quickSort);
        Car nissan2, ford2;
        nissan2 = new CarBuilder().model("Nissan").power(105).year(2002).build();
        ford2 = new CarBuilder().model("Ford").power(160).year(2015).build();
        list.add(nissan2);
        list.add(ford2);
        sorter.sort(list);
        assertIterableEquals(List.of(cherry, ferrari, ford, ford2, lada, nissan, nissan2, renault), list);
    }

    @Test
    void boundaryConditions() {
        QuickSort<Car> quickSort = new QuickSort<>();
        assertDoesNotThrow(() -> quickSort.sort(null, CarSortingRules.BY_YEAR));

        CustomList<Car> emptyList = new CustomList<>();
        assertDoesNotThrow(() -> quickSort.sort(emptyList, CarSortingRules.BY_YEAR));

        emptyList.add(nissan);
        assertDoesNotThrow(() -> quickSort.sort(emptyList, CarSortingRules.BY_YEAR));

        assertThrows(NullPointerException.class, () -> quickSort.sort(list, null));
    }

    @Test
    void evenOddSort() {
        EvenOddSorter<Car> evenOddSorter = new EvenOddSorter<>(new QuickSort<>(), Car::getPower);
        evenOddSorter.sort(list);
        assertIterableEquals(List.of(cherry, nissan, lada, renault, ferrari, ford), list);
    }

    @Test
    void evenOddSortWithComparator() {
        EvenOddSorter<Car> evenOddSorter = new EvenOddSorter<>(new QuickSort<>(), Car::getPower);
        evenOddSorter.sort(list, CarSortingRules.BY_YEAR);
        assertIterableEquals(List.of(nissan, ford, lada, ferrari, renault, cherry), list);
    }
}
