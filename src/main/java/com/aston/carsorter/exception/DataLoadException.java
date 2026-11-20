package com.aston.carsorter.exception;

public class DataLoadException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataLoadException(Throwable cause) {
        super("Ошибка загрузки", cause);
    }
}