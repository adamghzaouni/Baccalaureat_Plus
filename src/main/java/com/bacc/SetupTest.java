package com.bacc;

import com.bacc.dao.DatabaseConnection;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * SetupTest - Verification Class
 * 
 * Tests database connectivity and JavaFX runtime to ensure
 * the project infrastructure is correctly configured.
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class SetupTest extends Application {

    private static boolean databaseOk = false;
    private static String databaseMessage = "";

    /**
     * Test database connection before launching JavaFX
     */
    static {
        testDatabaseConnection();
    }

    /**
     * Test database connection
     */
    private static void testDatabaseConnection() {
        System.out.println("========================================");
        System.out.println("Testing Database Connection...");
        System.out.println("========================================");

        try {
            DatabaseConnection dbConnection = DatabaseConnection.getInstance();
            Connection conn = dbConnection.getConnection();

            if (conn != null && conn.isValid(5)) {
                System.out.println("✅ Database Connection Successful!");
                System.out.println("   Connected to: " + dbConnection.getUrl());
                System.out.println("   Username: " + dbConnection.getUsername());
                databaseOk = true;
                databaseMessage = "Database: Connected ✓";

                // Close the test connection
                dbConnection.closeConnection(conn);
            } else {
                System.out.println("❌ Database Connection Failed!");
                System.out.println("   Connection is null or invalid");
                databaseMessage = "Database: Connection Invalid ✗";
            }

        } catch (SQLException e) {
            System.out.println("❌ Database Connection Failed!");
            System.out.println("   SQL Error: " + e.getMessage());
            System.out.println("   Error Code: " + e.getErrorCode());
            System.out.println("   SQL State: " + e.getSQLState());
            System.out.println("\n⚠️  Please check:");
            System.out.println("   1. MySQL server is running");
            System.out.println("   2. Database 'baccalaureat_db' exists");
            System.out.println("   3. Username and password in application.properties are correct");
            System.out.println("   4. MySQL is listening on localhost:3306");
            databaseMessage = "Database: Error - " + e.getMessage();
        } catch (Exception e) {
            System.out.println("❌ Unexpected Error!");
            System.out.println("   Error: " + e.getMessage());
            e.printStackTrace();
            databaseMessage = "Database: Unexpected Error";
        }

        System.out.println("========================================\n");
    }

    /**
     * Start JavaFX application
     */
    @Override
    public void start(Stage primaryStage) {
        System.out.println("========================================");
        System.out.println("Testing JavaFX Runtime...");
        System.out.println("✅ JavaFX Runtime Successful!");
        System.out.println("========================================\n");

        // Create UI
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #2c3e50; -fx-padding: 20;");

        // Title label
        Label titleLabel = new Label("Baccalauréat+ Setup Test");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ecf0f1;");

        // JavaFX status
        Label javafxLabel = new Label("JavaFX: Running ✓");
        javafxLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2ecc71;");

        // Database status
        Label dbLabel = new Label(databaseMessage);
        if (databaseOk) {
            dbLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2ecc71;");
        } else {
            dbLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #e74c3c;");
        }

        // Overall status
        Label statusLabel;
        if (databaseOk) {
            statusLabel = new Label("✅ All Systems Ready!");
            statusLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2ecc71;");
        } else {
            statusLabel = new Label("❌ Check Console for Errors");
            statusLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        }

        root.getChildren().addAll(titleLabel, javafxLabel, dbLabel, statusLabel);

        Scene scene = new Scene(root, 400, 250);
        primaryStage.setTitle("Baccalauréat+ Setup Test");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        // Final console message
        System.out.println("========================================");
        System.out.println("Setup Test Complete!");
        System.out.println("========================================");
        if (databaseOk) {
            System.out.println("✅ Ready to proceed with development");
        } else {
            System.out.println("❌ Fix database connection before proceeding");
        }
        System.out.println("========================================\n");
    }

    /**
     * Main method
     */
    public static void main(String[] args) {
        launch(args);
    }
}
