package com.aston.carsorter;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class MainController {

    @FXML
    private Label statusLabel;

    public void initialize() {
        statusLabel.setText("Ready");
    }
}
