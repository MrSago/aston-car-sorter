// результат загрузки: полученные объекты и ошибки.
package com.aston.carsorter.application.port;

import java.util.Collections;
import java.util.List;

public record LoadResult<T>(List<T> items, List<LineError> errors) {

    public LoadResult {
        items = Collections.unmodifiableList(items);
        errors = Collections.unmodifiableList(errors);
    }
}
