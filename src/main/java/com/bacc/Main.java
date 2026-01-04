package com.bacc;

import com.bacc.dao.DatabaseConnection;
import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main Application Entry Point
 * 
 * Initializes the JavaFX application and database connection.
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class Main extends Application {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    @Override
    public void start(Stage primaryStage) {
        logger.info("Starting Baccalauréat+ Application");

        // Test database connection
        DatabaseConnection dbConnection = DatabaseConnection.getInstance();
        if (dbConnection.testConnection()) {
            logger.info("Database connection successful!");
        } else {
            logger.error("Database connection failed!");
        }

        // TODO: Load main FXML and set up primary stage
        primaryStage.setTitle("Baccalauréat+");
        primaryStage.show();
    }

    @Override
    public void stop() {
        logger.info("Shutting down Baccalauréat+ Application");
    }

    public static void main(String[] args) {
        logger.info("Launching Baccalauréat+");
        launch(args);
    }
}
