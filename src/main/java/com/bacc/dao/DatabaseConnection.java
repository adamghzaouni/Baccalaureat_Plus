package com.bacc.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * DatabaseConnection - Singleton Pattern
 * 
 * Manages MySQL database connections for the Baccalauréat+ application.
 * Thread-safe implementation using synchronized getInstance method.
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class DatabaseConnection {

    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);

    // Singleton instance
    private static DatabaseConnection instance;

    // Database connection properties
    private String url;
    private String username;
    private String password;
    private String driver;

    /**
     * Private constructor - loads configuration from application.properties
     */
    private DatabaseConnection() {
        loadDatabaseProperties();
        loadDriver();
    }

    /**
     * Get the singleton instance of DatabaseConnection
     * Thread-safe implementation
     * 
     * @return DatabaseConnection instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Load database properties from application.properties file
     */
    private void loadDatabaseProperties() {
        Properties properties = new Properties();

        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                logger.error("Unable to find application.properties");
                throw new RuntimeException("Configuration file not found");
            }

            properties.load(input);

            // Load database configuration
            this.url = properties.getProperty("db.url");
            this.username = properties.getProperty("db.username");
            this.password = properties.getProperty("db.password");
            this.driver = properties.getProperty("db.driver");

            logger.info("Database configuration loaded successfully");

        } catch (IOException e) {
            logger.error("Error loading database properties", e);
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    /**
     * Load the MySQL JDBC driver
     */
    private void loadDriver() {
        try {
            Class.forName(driver);
            logger.info("MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            logger.error("MySQL JDBC Driver not found", e);
            throw new RuntimeException("Database driver not found", e);
        }
    }

    /**
     * Get a new database connection
     * 
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            logger.debug("Database connection established");
            return connection;
        } catch (SQLException e) {
            logger.error("Failed to establish database connection", e);
            throw e;
        }
    }

    /**
     * Close a database connection
     * 
     * @param connection the connection to close
     */
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                logger.debug("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }

    /**
     * Test the database connection
     * 
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection connection = getConnection()) {
            boolean isValid = connection.isValid(5);
            if (isValid) {
                logger.info("Database connection test successful");
            } else {
                logger.warn("Database connection test failed");
            }
            return isValid;
        } catch (SQLException e) {
            logger.error("Database connection test failed", e);
            return false;
        }
    }

    /**
     * Get the database URL
     * 
     * @return database URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Get the database username
     * 
     * @return database username
     */
    public String getUsername() {
        return username;
    }
}
