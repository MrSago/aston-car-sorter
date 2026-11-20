module com.aston.carsorter {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;

    opens com.aston.carsorter.ui to javafx.fxml;
    exports com.aston.carsorter;
}
