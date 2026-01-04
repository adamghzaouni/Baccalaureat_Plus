package com.bacc.dao;

import com.bacc.model.Category;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * CategoryDAO - Data Access Object for Category
 * 
 * Handles all database operations related to categories.
 * Follows the DAO pattern for clean separation of concerns.
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class CategoryDAO {

    private static final Logger logger = LoggerFactory.getLogger(CategoryDAO.class);
    private final DatabaseConnection dbConnection;

    /**
     * Constructor
     */
    public CategoryDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    /**
     * Find a category by ID
     * 
     * @param id category ID
     * @return Optional containing the category if found
     */
    public Optional<Category> findById(int id) {
        String query = "SELECT id, name FROM categories WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category(
                            rs.getInt("id"),
                            rs.getString("name"));
                    logger.debug("Found category: {}", category);
                    return Optional.of(category);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding category by ID: " + id, e);
        }

        return Optional.empty();
    }

    /**
     * Find a category by name
     * 
     * @param name category name
     * @return Optional containing the category if found
     */
    public Optional<Category> findByName(String name) {
        String query = "SELECT id, name FROM categories WHERE name = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Category category = new Category(
                            rs.getInt("id"),
                            rs.getString("name"));
                    logger.debug("Found category: {}", category);
                    return Optional.of(category);
                }
            }

        } catch (SQLException e) {
            logger.error("Error finding category by name: " + name, e);
        }

        return Optional.empty();
    }

    /**
     * Get all categories
     * 
     * @return List of all categories
     */
    public List<Category> findAll() {
        List<Category> categories = new ArrayList<>();
        String query = "SELECT id, name FROM categories ORDER BY name";

        try (Connection conn = dbConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Category category = new Category(
                        rs.getInt("id"),
                        rs.getString("name"));
                categories.add(category);
            }

            logger.debug("Found {} categories", categories.size());

        } catch (SQLException e) {
            logger.error("Error retrieving all categories", e);
        }

        return categories;
    }

    /**
     * Insert a new category
     * 
     * @param category the category to insert
     * @return the inserted category with generated ID
     */
    public Optional<Category> insert(Category category) {
        String query = "INSERT INTO categories (name) VALUES (?)";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, category.getName());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        category.setId(generatedKeys.getInt(1));
                        logger.info("Category inserted successfully: {}", category);
                        return Optional.of(category);
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Error inserting category: " + category.getName(), e);
        }

        return Optional.empty();
    }

    /**
     * Update an existing category
     * 
     * @param category the category to update
     * @return true if update was successful
     */
    public boolean update(Category category) {
        String query = "UPDATE categories SET name = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, category.getName());
            stmt.setInt(2, category.getId());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Category updated successfully: {}", category);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error updating category: " + category.getId(), e);
        }

        return false;
    }

    /**
     * Delete a category by ID
     * 
     * @param id category ID
     * @return true if deletion was successful
     */
    public boolean delete(int id) {
        String query = "DELETE FROM categories WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                logger.info("Category deleted successfully: ID {}", id);
                return true;
            }

        } catch (SQLException e) {
            logger.error("Error deleting category: " + id, e);
        }

        return false;
    }

    /**
     * Get all categories
     * Alias for findAll() - more descriptive for service layer
     * 
     * @return List of all categories
     */
    public List<Category> getAllCategories() {
        return findAll();
    }
}
