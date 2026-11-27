module com.aston.carsorter {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires static org.junit.jupiter.api;

    opens com.aston.carsorter.ui to javafx.fxml;
    exports com.aston.carsorter;
}
