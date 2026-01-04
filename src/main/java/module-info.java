module com.bacc {
    // JavaFX modules
    requires javafx.controls;
    requires javafx.fxml;

    // Database
    requires java.sql;

    // HTTP Client for API calls
    requires java.net.http;

    // JSON parsing
    requires com.google.gson;

    // Logging
    requires org.slf4j;

    // Opens packages for JavaFX reflection (FXML)
    opens com.bacc to javafx.fxml;
    opens com.bacc.model to javafx.base;

    // Exports main packages
    exports com.bacc;
    exports com.bacc.model;
    exports com.bacc.service;
    exports com.bacc.dao;
    exports com.bacc.util;
}
