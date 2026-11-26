package com.aston.carsorter.domain;

import java.io.Serial;

public class DataLoadException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
