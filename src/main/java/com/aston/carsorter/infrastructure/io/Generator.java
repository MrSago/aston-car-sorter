// Поставляет новый валидный объект при каждом вызове.
package com.aston.carsorter.infrastructure.io;

@FunctionalInterface
public interface Generator<T> {

    T next();
}
