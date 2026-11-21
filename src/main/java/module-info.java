module com.aston.carsorter {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires static org.junit.jupiter.api;

    opens com.aston.carsorter.ui to javafx.fxml;
    opens com.aston.carsorter.sorting to org.junit.platform.commons;
    exports com.aston.carsorter;
}
