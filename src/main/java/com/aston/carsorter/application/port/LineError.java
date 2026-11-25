//описание ошибки конкретной строки.
package com.aston.carsorter.application.port;

import java.util.Objects;

public record LineError(int line, String message) {

    public LineError {
        if (line < 1) {
            throw new IllegalArgumentException("Номер строки должен быть больше 0: " + line);
        }
        Objects.requireNonNull(message, "message");
    }
}
