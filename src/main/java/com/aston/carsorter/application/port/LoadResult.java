//результат загрузки: полученные объекты и ошибки.
package com.aston.carsorter.application.port;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public record LoadResult<T>(List<T> items, List<LineError> errors) {

    public LoadResult {
        // Одна только неизменяемая обёртка не защищает от изменений исходных списков.
        items = Collections.unmodifiableList(new LinkedList<>(Objects.requireNonNull(items, "items")));
        errors = Collections.unmodifiableList(new LinkedList<>(Objects.requireNonNull(errors, "errors")));
    }
}
