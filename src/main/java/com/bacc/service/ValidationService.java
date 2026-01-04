package com.bacc.service;

import com.bacc.dao.WordDAO;
import com.bacc.model.Category;
import com.bacc.util.ConfigurationManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * ValidationService
 * 
 * Handles word validation using a two-tier approach:
 * 1. Check local database cache (fast)
 * 2. Query external web API if not found locally
 * 3. Save validated words to database for future use
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class ValidationService {

    private static final Logger logger = LoggerFactory.getLogger(ValidationService.class);

    private final WordDAO wordDAO;
    private final HttpClient httpClient;
    private final String apiBaseUrl;
    private final int apiTimeout;
    private final Gson gson;

    /**
     * Constructor - initializes with configuration
     */
    public ValidationService() {
        this.wordDAO = new WordDAO();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.gson = new Gson();

        // Load API configuration from properties
        ConfigurationManager config = ConfigurationManager.getInstance();
        this.apiBaseUrl = config.getProperty("api.validation.url",
                "https://api.dictionaryapi.dev/api/v2/entries/fr/");
        this.apiTimeout = config.getIntProperty("api.timeout", 5000);

        logger.info("ValidationService initialized with API: {}", apiBaseUrl);
    }

    /**
     * Validate a word for a given category
     * 
     * Process:
     * 1. Check local database cache
     * 2. If not found, query external API
     * 3. If API confirms validity, save to database
     * 
     * @param word     the word to validate
     * @param category the category context
     * @return true if word is valid, false otherwise
     */
    public boolean validateWord(String word, Category category) {
        if (word == null || word.trim().isEmpty()) {
            logger.warn("Validation failed: word is null or empty");
            return false;
        }

        if (category == null) {
            logger.warn("Validation failed: category is null");
            return false;
        }

        String normalizedWord = word.trim().toLowerCase();

        // Step 1: Check local database cache
        logger.debug("Checking local database for word: {} (category: {})",
                normalizedWord, category.getName());

        if (wordDAO.exists(normalizedWord, category.getId())) {
            logger.info("✅ Word found in local cache: {}", normalizedWord);
            return true;
        }

        // Step 2: Query external API
        logger.debug("Word not in cache, querying external API...");
        boolean isValidFromApi = validateWordWithApi(normalizedWord);

        if (isValidFromApi) {
            // Step 3: Save to database for future use
            logger.info("✅ Word validated by API: {}", normalizedWord);
            boolean saved = wordDAO.save(normalizedWord, category.getId());

            if (saved) {
                logger.info("Word saved to database cache: {}", normalizedWord);
            } else {
                logger.warn("Failed to save validated word to database: {}", normalizedWord);
            }

            return true;
        }

        logger.info("❌ Word validation failed: {}", normalizedWord);
        return false;
    }

    /**
     * Validate a word using external web API
     * 
     * @param word the word to validate
     * @return true if API confirms word exists, false otherwise
     */
    private boolean validateWordWithApi(String word) {
        try {
            // Build API URL
            String apiUrl = apiBaseUrl + word;
            logger.debug("API Request: {}", apiUrl);

            // Create HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .timeout(Duration.ofMillis(apiTimeout))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            // Send request and get response
            HttpResponse<String> response = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());

            logger.debug("API Response Status: {}", response.statusCode());

            // Check HTTP status code
            if (response.statusCode() == 200) {
                // Parse JSON response
                String jsonResponse = response.body();
                logger.debug("API Response Body: {}", jsonResponse);

                // Parse and validate JSON structure
                JsonElement jsonElement = gson.fromJson(jsonResponse, JsonElement.class);

                if (jsonElement.isJsonArray()) {
                    JsonArray jsonArray = jsonElement.getAsJsonArray();
                    // If we get a non-empty array, the word exists
                    boolean isValid = jsonArray.size() > 0;
                    logger.debug("API validation result: {}", isValid ? "VALID" : "INVALID");
                    return isValid;
                }
            } else if (response.statusCode() == 404) {
                logger.debug("Word not found in dictionary (404)");
                return false;
            } else {
                logger.warn("Unexpected API response code: {}", response.statusCode());
                return false;
            }

        } catch (java.net.http.HttpTimeoutException e) {
            logger.error("API request timeout for word: " + word, e);
            return false;
        } catch (java.io.IOException e) {
            logger.error("Network error during API request for word: " + word, e);
            return false;
        } catch (InterruptedException e) {
            logger.error("API request interrupted for word: " + word, e);
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error validating word with API: " + word, e);
            return false;
        }

        return false;
    }

    /**
     * Batch validate multiple words
     * 
     * @param words    array of words to validate
     * @param category the category context
     * @return array of validation results (same order as input)
     */
    public boolean[] validateWords(String[] words, Category category) {
        boolean[] results = new boolean[words.length];

        for (int i = 0; i < words.length; i++) {
            results[i] = validateWord(words[i], category);
        }

        return results;
    }

    /**
     * Get validation statistics
     * 
     * @return total count of cached validated words
     */
    public int getCachedWordCount() {
        return wordDAO.countValidatedWords();
    }
}
