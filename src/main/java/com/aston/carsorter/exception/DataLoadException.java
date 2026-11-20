package com.aston.carsorter.exception;

public class DataLoadException extends RuntimeException {
    public DataLoadException(Throwable cause) {
        super("Ошибка загрузки", cause);
    }
}