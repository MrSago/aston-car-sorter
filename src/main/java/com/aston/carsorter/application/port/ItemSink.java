//интерфейс передачи данных на сохранение.
package com.aston.carsorter.application.port;

import java.util.List;

@FunctionalInterface
public interface ItemSink<T> {

    void append(List<T> items);
}
