package com.aston.carsorter.collection;

import java.util.AbstractList;
import java.util.Collection;
import java.util.Objects;
import java.util.RandomAccess;

public final class CustomList<T> extends AbstractList<T> implements RandomAccess {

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
    public int size() {
        return size;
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

        ensureCapacity(size + 1);
        modCount++;

        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = element;
        size++;
    }

    @Override
    public T remove(int index) {
        Objects.checkIndex(index, size);
        modCount++;

        T removed = elementAt(index);
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null;

        return removed;
    }

    @Override
    public void clear() {
        modCount++;
        for (int i = 0; i < size; i++) {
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
        int numMoved = size - to;

        if (numMoved > 0) {
            System.arraycopy(elements, to, elements, from, numMoved);
        }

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
            throw new IllegalArgumentException("отрицательное значение ёмкости: " + required);
        }

        int oldCapacity = elements.length;
        if (required <= oldCapacity) {
            return;
        }

        int newCapacity = oldCapacity * 2;
        if (newCapacity < required) {
            newCapacity = required;
        }

        Object[] newElements = new Object[newCapacity];
        System.arraycopy(elements, 0, newElements, 0, size);
        elements = newElements;
    }
}
