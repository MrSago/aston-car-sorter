// Задаёт строковый формат объекта для хранения.
package com.aston.carsorter.infrastructure.io;

@FunctionalInterface
public interface LineFormatter<T> {

    String format(T item);
}
