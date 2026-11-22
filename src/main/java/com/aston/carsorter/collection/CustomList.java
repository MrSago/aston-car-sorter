package com.aston.carsorter.collection;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

public class CustomList<T> implements Iterable<T> {
    private static final int DEFAULT_CAPACITY = 5;
    private Object[] elements;
    private int size;

    public CustomList() {
        this.elements = new Object[DEFAULT_CAPACITY];
    }

    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) elements[index];
    }

    public T set(int index, T element) {
        Objects.requireNonNull(element, "Элемент не может быть null");
        checkIndex(index);

        T oldElement = (T) elements[index];
        elements[index] = element;
        return oldElement;
    }

    public void add(T element) {
        Objects.requireNonNull(element, "Элемент не может быть null");

        if (size == elements.length) {
            resize();
        }

        elements[size] = element;
        size++;
    }

    public CustomList<T> copy() {
        CustomList<T> copy = new CustomList<>();
        for (T element : this) {
            copy.add(element);
        }
        return copy;
    }

    public int size() {
        return size;
    }

    private void resize() {
        Object[] newElements = new Object[elements.length * 2];
        for (int i = 0; i < elements.length; i++) {
            newElements[i] = elements[i];
        }
        elements = newElements;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(String.format("Индекс: %d, Размер: %d", index, size));
        }
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private int current = 0;

            @Override
            public boolean hasNext() {
                return current < size;
            }

            @Override
            public T next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Больше нет элементов");
                }
                return get(current++);
            }
        };
    }
}
