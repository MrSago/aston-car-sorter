package com.aston.carsorter.handleUnitTest;

import com.aston.carsorter.collection.CustomList;

public class CustomListTest {

    public static void run() {
        addAndGet();
        addResize();
        setReturnsOld();
        addNullThrows();
        setNullThrows();
        getWrongIndexThrows();
        setWrongIndexThrows();
        iteratorForeach();
        emptyListIterator();
        System.out.println("  ✔ CustomListTest");
    }

    private static void addAndGet() {
        CustomList<String> list = new CustomList<>();
        list.add("a");
        list.add("b");
        Assert.assertEquals(2, list.size());
        Assert.assertEquals("a", list.get(0));
        Assert.assertEquals("b", list.get(1));
    }

    private static void addResize() {
        CustomList<Integer> list = new CustomList<>();   // capacity = 5
        for (int i = 0; i < 20; i++) {
            list.add(i);
        }
        Assert.assertEquals(20, list.size());
        Assert.assertEquals(19, list.get(19));
        Assert.assertEquals(0, list.get(0));
    }

    private static void setReturnsOld() {
        CustomList<String> list = new CustomList<>();
        list.add("a");
        list.add("b");
        String old = list.set(1, "c");
        Assert.assertEquals("b", old);
        Assert.assertEquals("c", list.get(1));
    }

    private static void addNullThrows() {
        CustomList<String> list = new CustomList<>();
        Assert.assertThrows(NullPointerException.class, () -> list.add(null));
    }

    private static void setNullThrows() {
        CustomList<String> list = new CustomList<>();
        list.add("a");
        Assert.assertThrows(NullPointerException.class, () -> list.set(0, null));
    }

    private static void getWrongIndexThrows() {
        CustomList<String> list = new CustomList<>();
        list.add("a");
        Assert.assertThrows(IndexOutOfBoundsException.class, () -> list.get(5));
        Assert.assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
    }

    private static void setWrongIndexThrows() {
        CustomList<String> list = new CustomList<>();
        list.add("a");
        Assert.assertThrows(IndexOutOfBoundsException.class, () -> list.set(5, "b"));
    }

    private static void iteratorForeach() {
        CustomList<Integer> list = new CustomList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        int sum = 0;
        for (Integer v : list) {
            sum += v;
        }
        Assert.assertEquals(6, sum);
    }

    private static void emptyListIterator() {
        CustomList<Integer> list = new CustomList<>();
        int count = 0;
        for (Integer ignored : list) {
            count++;
        }
        Assert.assertEquals(0, count);
    }
}