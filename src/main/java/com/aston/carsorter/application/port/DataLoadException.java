//ошибка загрузки.
package com.aston.carsorter.application.port;

public final class DataLoadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataLoadException(String message) {
        super(message);
    }

    public DataLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
