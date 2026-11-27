package com.aston.carsorter.infrastructure.io;

@FunctionalInterface
public interface LineParser<T> {

    T parse(String line);
}
