package com.aston.carsorter.ui;

import java.util.Objects;

public record EntityTab<T>(EntityPresentation<T> presentation, EntityViewModel<T> viewModel) {

    public EntityTab {
        Objects.requireNonNull(presentation, "presentation");
        Objects.requireNonNull(viewModel, "viewModel");
    }
}
