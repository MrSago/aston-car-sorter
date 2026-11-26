package com.aston.carsorter.domain;

import java.io.Serial;

public class OperationCancelledException extends Exception {

    @Serial
    private static final long serialVersionUID = 1L;

    public OperationCancelledException(String message) {
        super(message);
    }

    public OperationCancelledException(String message, Throwable cause) {
        super(message, cause);
    }
}
