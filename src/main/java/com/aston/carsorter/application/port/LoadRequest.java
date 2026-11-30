package com.aston.carsorter.application.port;

import java.nio.file.Path;
import java.util.Objects;

public sealed interface LoadRequest {

    int MAX_ITEMS = 100_000;

    record FromFile(Path path) implements LoadRequest {

        public FromFile {
            Objects.requireNonNull(path, "path");
        }
    }

    record Generated(int count) implements LoadRequest {

        public Generated {
            if (count < 1 || count > MAX_ITEMS) {
                throw new IllegalArgumentException("количество должно быть от 1 до " + MAX_ITEMS + ": " + count);
            }
        }
    }

    record Manual(String text) implements LoadRequest {

        public Manual {
            Objects.requireNonNull(text, "text");
        }
    }
}
