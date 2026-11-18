package com.aston.carsorter.ui;

import com.aston.carsorter.clock.ClockText;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.util.Duration;

public class MainController {

    private final ClockText clockText = ClockText.system();

    @FXML
    private Label statusLabel;

    @FXML
    private Label clockLabel;

    public void initialize() {
        statusLabel.setText("Ready");
        updateClock();
        startClock();
    }

    private void startClock() {
        Timeline timeline =
                new Timeline(new KeyFrame(Duration.ZERO, event -> updateClock()), new KeyFrame(Duration.seconds(1)));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.setDelay(Duration.millis(clockText.untilNextSecond().toMillis()));
        timeline.play();
    }

    private void updateClock() {
        clockLabel.setText(clockText.now());
    }
}
