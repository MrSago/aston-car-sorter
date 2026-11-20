package com.aston.carsorter;

import com.aston.carsorter.logging.AppLogging;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void init() {
        AppLogging.initialize();
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("ui/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 640, 480);
        stage.setTitle("Aston Car Sorter");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        AppLogging.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
