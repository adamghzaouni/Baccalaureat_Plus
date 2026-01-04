package com.bacc.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigurationManager - Singleton Pattern
 * 
 * Centralized configuration management for the application.
 * Loads and provides access to application.properties.
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class ConfigurationManager {

    private static final Logger logger = LoggerFactory.getLogger(ConfigurationManager.class);
    private static ConfigurationManager instance;

    private Properties properties;

    /**
     * Private constructor - loads application properties
     */
    private ConfigurationManager() {
        loadProperties();
    }

    /**
     * Get the singleton instance
     * 
     * @return ConfigurationManager instance
     */
    public static synchronized ConfigurationManager getInstance() {
        if (instance == null) {
            instance = new ConfigurationManager();
        }
        return instance;
    }

    /**
     * Load properties from application.properties file
     */
    private void loadProperties() {
        properties = new Properties();

        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties")) {

            if (input == null) {
                logger.error("Unable to find application.properties");
                throw new RuntimeException("Configuration file not found");
            }

            properties.load(input);
            logger.info("Application properties loaded successfully");

        } catch (IOException e) {
            logger.error("Error loading application properties", e);
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    /**
     * Get a property value by key
     * 
     * @param key property key
     * @return property value or null if not found
     */
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    /**
     * Get a property value with a default fallback
     * 
     * @param key          property key
     * @param defaultValue default value if key not found
     * @return property value or default value
     */
    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * Get an integer property value
     * 
     * @param key property key
     * @return integer value
     * @throws NumberFormatException if value cannot be parsed as integer
     */
    public int getIntProperty(String key) {
        String value = getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Property not found: " + key);
        }
        return Integer.parseInt(value);
    }

    /**
     * Get an integer property value with default fallback
     * 
     * @param key          property key
     * @param defaultValue default value if key not found or parsing fails
     * @return integer value or default
     */
    public int getIntProperty(String key, int defaultValue) {
        try {
            String value = getProperty(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value for key: " + key, e);
            return defaultValue;
        }
    }

    /**
     * Get a boolean property value
     * 
     * @param key property key
     * @return boolean value
     */
    public boolean getBooleanProperty(String key) {
        String value = getProperty(key);
        return Boolean.parseBoolean(value);
    }

    /**
     * Get a boolean property value with default fallback
     * 
     * @param key          property key
     * @param defaultValue default value if key not found
     * @return boolean value or default
     */
    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = getProperty(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
}
