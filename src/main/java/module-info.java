module com.aston.carsorter {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;

    opens com.aston.carsorter to javafx.fxml;
    exports com.aston.carsorter;
}
