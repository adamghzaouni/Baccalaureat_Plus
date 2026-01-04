package com.bacc.dao;

import com.bacc.model.Word;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * WordDAO - Data Access Object for Word
 * 
 * Handles all database operations related to words.
 * Includes methods for validation and category-based queries.
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class WordDAO {

    private static final Logger logger = LoggerFactory.getLogger(WordDAO.class);
    private final DatabaseConnection dbConnection;

    /**
     * Constructor
     */
    public WordDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Find a word by ID
     * 
     * @param id word ID
     * @return Optional containing the word if found
     */
    public Optional<Word> findById(int id) {
        String query = "SELECT id, content, category_id, is_validated FROM words WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Word word = new Word(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getInt("category_id"),
                            rs.getBoolean("is_validated"));
                    logger.debug("Found word: {}", word);
                    return Optional.of(word);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding word by ID: " + id, e);
        }

        return Optional.empty();
    }

    /**
     * Find a word by content and category
     * Critical for validation: check if word exists for a specific category
     * 
     * @param content    word content
     * @param categoryId category ID
     * @return Optional containing the word if found
     */
    public Optional<Word> findByContentAndCategory(String content, int categoryId) {
        String query = "SELECT id, content, category_id, is_validated " +
                "FROM words WHERE content = ? AND category_id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, content);
            stmt.setInt(2, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Word word = new Word(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getInt("category_id"),
                            rs.getBoolean("is_validated"));
                    logger.debug("Found word in database: {}", word);
                    return Optional.of(word);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding word: " + content + " for category: " + categoryId, e);
        }

        return Optional.empty();
    }

    /**
     * Get all validated words for a category
     * 
     * @param categoryId category ID
     * @return List of validated words
     */
    public List<Word> findValidatedByCategory(int categoryId) {
        List<Word> words = new ArrayList<>();
        String query = "SELECT id, content, category_id, is_validated " +
                "FROM words WHERE category_id = ? AND is_validated = TRUE " +
                "ORDER BY content";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, categoryId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Word word = new Word(
                            rs.getInt("id"),
                            rs.getString("content"),
                            rs.getInt("category_id"),
                            rs.getBoolean("is_validated"));
                    words.add(word);
                }
            }

            logger.debug("Found {} validated words for category {}", words.size(), categoryId);

        } catch (SQLException e) {
            logger.error("Error finding validated words for category: " + categoryId, e);
        }

        return words;
    }

    /**
     * Insert a new word
     * 
     * @param word the word to insert
     * @return the inserted word with generated ID
     */
    public Optional<Word> insert(Word word) {
        String query = "INSERT INTO words (content, category_id, is_validated) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, word.getContent());
            stmt.setInt(2, word.getCategoryId());
            stmt.setBoolean(3, word.isValidated());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        word.setId(generatedKeys.getInt(1));
                        logger.info("Word inserted successfully: {}", word);
                        return Optional.of(word);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Error inserting word: " + word.getContent(), e);
        }

        return Optional.empty();
    }

    /**
     * Update a word's validation status
     * 
     * @param id          word ID
     * @param isValidated new validation status
     * @return true if update was successful
     */
    public boolean updateValidationStatus(int id, boolean isValidated) {
        String query = "UPDATE words SET is_validated = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setBoolean(1, isValidated);
            stmt.setInt(2, id);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Word validation status updated: ID {} -> {}", id, isValidated);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error updating word validation status: " + id, e);
        }

        return false;
    }

    /**
     * Delete a word by ID
     * 
     * @param id word ID
     * @return true if deletion was successful
     */
    public boolean delete(int id) {
        String query = "DELETE FROM words WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Word deleted successfully: ID {}", id);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error deleting word: " + id, e);
        }

        return false;
    }

    /**
     * Get total count of validated words
     * 
     * @return count of validated words
     */
    public int countValidatedWords() {
        String query = "SELECT COUNT(*) as total FROM words WHERE is_validated = TRUE";

        try (Connection conn = dbConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            logger.error("Error counting validated words", e);
        }

        return 0;
    }

    /**
     * Check if a word exists in the database for a specific category
     * Used by ValidationService for local cache checking
     * 
     * @param word       word content to check
     * @param categoryId category ID
     * @return true if word exists and is validated
     */
    public boolean exists(String word, int categoryId) {
        Optional<Word> result = findByContentAndCategory(word, categoryId);
        return result.isPresent() && result.get().isValidated();
    }

    /**
     * Save a validated word to the database
     * Used by ValidationService when API confirms word validity
     * 
     * @param word       word content
     * @param categoryId category ID
     * @return true if save was successful
     */
    public boolean save(String word, int categoryId) {
        // Check if word already exists
        Optional<Word> existing = findByContentAndCategory(word, categoryId);

        if (existing.isPresent()) {
            // Update validation status if not already validated
            if (!existing.get().isValidated()) {
                return updateValidationStatus(existing.get().getId(), true);
            }
            return true; // Already exists and validated
        }

        // Insert new word
        Word newWord = new Word(word, categoryId);
        newWord.setValidated(true);
        Optional<Word> inserted = insert(newWord);

        return inserted.isPresent();
    }
}
