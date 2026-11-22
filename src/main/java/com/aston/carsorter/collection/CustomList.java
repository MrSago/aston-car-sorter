package com.aston.carsorter.collection;

import java.util.AbstractList;
import java.util.Collection;
import java.util.Objects;
import java.util.RandomAccess;

public class CustomList<T> extends AbstractList<T> implements RandomAccess {

    private static final int DEFAULT_CAPACITY = 10;

    private Object[] elements;
    private int size;

    public CustomList() {
        this.elements = new Object[DEFAULT_CAPACITY];
    }

    public CustomList(Collection<? extends T> source) {
        Object[] copy = source.toArray();
        size = copy.length;
        elements = new Object[Math.max(size, DEFAULT_CAPACITY)];
        System.arraycopy(copy, 0, elements, 0, size);
    }

    @Override
    public T get(int index) {
        Objects.checkIndex(index, size);
        return elementAt(index);
    }

    @Override
    public T set(int index, T element) {
        Objects.checkIndex(index, size);
        T oldElement = elementAt(index);
        elements[index] = element;
        return oldElement;
    }

    @Override
    public void add(int index, T element) {
        Objects.checkIndex(index, size + 1);
        modCount++;
        ensureCapacity(size + 1);
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = element;
        size++;
    }

    @Override
    public T remove(int index) {
        Objects.checkIndex(index, size);
        modCount++;
        T removed = elementAt(index);
        System.arraycopy(elements, index + 1, elements, index, size - index - 1);
        elements[--size] = null;
        return removed;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        modCount++;
        for (int i = size; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public Object[] toArray() {
        Object[] copy = new Object[size];
        System.arraycopy(elements, 0, copy, 0, size);
        return copy;
    }

    @Override
    protected void removeRange(int from, int to) {
        Objects.checkFromToIndex(from, to, size);
        modCount++;
        int removed = to - from;
        System.arraycopy(elements, to, elements, from, size - to);
        for (int i = size - removed; i < size; i++) {
            elements[i] = null;
        }
        size -= removed;
    }

    @SuppressWarnings("unchecked")
    private T elementAt(int index) {
        return (T) elements[index];
    }

    private void ensureCapacity(int required) {
        if (required < 0) {
            throw new IllegalArgumentException("Отрицательное значение емкости: " + required);
        }

        int oldCapacity = elements.length;
        if (required <= oldCapacity) {
            return;
        }

        long grown;
        // Мягкая формула увеличения размерности массива,
        // маленькие массивы растут быстро, большие медленней
        if (oldCapacity < 256) {
            grown = (long) oldCapacity * 2;
        } else {
            grown = oldCapacity + ((oldCapacity + 768L) >> 2);
        }

        long newCapacity = Math.max(required, grown);
        if (newCapacity > Integer.MAX_VALUE - 10L) {
            throw new OutOfMemoryError("Требуемый размер массива слишком большой");
        }

        int capacity = (int) newCapacity;

        Object[] newElements = new Object[capacity];
        System.arraycopy(elements, 0, newElements, 0, oldCapacity);

        elements = newElements;
    }
}
