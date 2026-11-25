// описание способа загрузки: файл, генерация или ручной ввод.
package com.aston.carsorter.application.port;

import java.nio.file.Path;
import java.util.Objects;

public sealed interface LoadRequest {

    record FromFile(Path path) implements LoadRequest {
        public FromFile {
            Objects.requireNonNull(path, "path");
        }
    }

    record Generated(int count) implements LoadRequest {
        public Generated {
            if (count < 1) {
                throw new IllegalArgumentException("Количество должно быть больше 0: " + count);
            }
        }
    }

    record Manual(String text) implements LoadRequest {
        public Manual {
            Objects.requireNonNull(text, "text");
        }
    }
}
