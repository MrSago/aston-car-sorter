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

        for (int i = 0; i < size; i++) {
            elements[i] = copy[i];
        }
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

        for (int i = size; i > index; i--) {
            elements[i] = elements[i - 1];
        }
        elements[index] = element;
        size++;
    }

    @Override
    public T remove(int index) {
        Objects.checkIndex(index, size);
        modCount++;
        T removed = elementAt(index);

        for (int i = index; i < size - 1; i++) {
            elements[i] = elements[i + 1];
        }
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

        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }

    @Override
    public Object[] toArray() {

        Object[] copy = new Object[size];
        for (int i = 0; i < size; i++) {
            copy[i] = elements[i];
        }
        return copy;
    }

    @Override
    protected void removeRange(int from, int to) {
        Objects.checkFromToIndex(from, to, size);
        modCount++;
        int removed = to - from;

        for (int i = from; i < size - removed; i++) {
            elements[i] = elements[i + removed];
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
            throw new IllegalArgumentException("Отрицательное значение емкости: " + required);
        }

        int oldCapacity = elements.length;
        if (required <= oldCapacity) {
            return;
        }

        long grown;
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

        for (int i = 0; i < oldCapacity; i++) {
            newElements[i] = elements[i];
        }

        elements = newElements;
    }
}
