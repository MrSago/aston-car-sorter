package com.aston.carsorter.infrastructure.io;

@FunctionalInterface
public interface Generator<T> {

    T next();
}
