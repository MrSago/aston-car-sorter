module com.aston.carsorter {
    requires transitive javafx.graphics;
    requires javafx.controls;
    requires javafx.fxml;
    requires static org.junit.jupiter.api;

    exports com.aston.carsorter;
    exports com.aston.carsorter.collection;
    exports com.aston.carsorter.domain;
    exports com.aston.carsorter.domain.car;
    exports com.aston.carsorter.domain.field;
    exports com.aston.carsorter.application.port;
    exports com.aston.carsorter.infrastructure.car;

    opens com.aston.carsorter.ui to javafx.fxml;
    opens com.aston.carsorter.sorting to org.junit.platform.commons;
}