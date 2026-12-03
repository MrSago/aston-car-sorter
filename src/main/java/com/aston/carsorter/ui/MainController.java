package com.aston.carsorter.ui;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public final class MainController {

    private static final String ENTITY_PANE = "entity-pane.fxml";

    private final List<EntityTab<?>> tabs;

    @FXML
    private TabPane tabPane;

    public MainController(List<EntityTab<?>> tabs) {
        this.tabs = List.copyOf(tabs);
    }

    @FXML
    public void initialize() {
        for (EntityTab<?> tab : tabs) {
            tabPane.getTabs().add(createTab(tab));
        }
    }

    @FXML
    @SuppressWarnings("unused")
    private void onExit() {
        Platform.exit();
    }

    private <T> Tab createTab(EntityTab<T> entityTab) {
        FXMLLoader loader = new FXMLLoader(MainController.class.getResource(ENTITY_PANE));
        loader.setController(new EntityPaneController<>(entityTab));
        try {
            return new Tab(entityTab.presentation().title(), loader.load());
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось загрузить " + ENTITY_PANE, e);
        }
    }
}
