package com.bacc;

import com.bacc.dao.CategoryDAO;
import com.bacc.model.Category;
import com.bacc.service.ValidationService;

import java.util.List;

/**
 * ValidationTest - Test the ValidationService
 * 
 * Demonstrates the word validation workflow:
 * 1. Load categories from database
 * 2. Test word validation with local cache
 * 3. Test word validation with API
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class ValidationTest {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Baccalauréat+ Validation Test");
        System.out.println("========================================\n");

        try {
            // Initialize services
            CategoryDAO categoryDAO = new CategoryDAO();
            ValidationService validationService = new ValidationService();

            // Get all categories
            System.out.println("Loading categories from database...");
            List<Category> categories = categoryDAO.getAllCategories();

            if (categories.isEmpty()) {
                System.out.println("❌ No categories found in database!");
                System.out.println("   Please run the schema.sql script first.");
                return;
            }

            System.out.println("✅ Loaded " + categories.size() + " categories:");
            for (Category category : categories) {
                System.out.println("   - " + category.getName() + " (ID: " + category.getId() + ")");
            }
            System.out.println();

            // Get a test category (e.g., "Pays" - Country)
            Category testCategory = categories.stream()
                    .filter(c -> c.getName().equalsIgnoreCase("Pays"))
                    .findFirst()
                    .orElse(categories.get(0));

            System.out.println("Testing with category: " + testCategory.getName());
            System.out.println("========================================\n");

            // Test words
            String[] testWords = {
                    "France", // Should be valid (country)
                    "Allemagne", // Should be valid (Germany)
                    "Espagne", // Should be valid (Spain)
                    "XyZabc123" // Should be invalid (nonsense)
            };

            // Display cache stats before
            int cachedBefore = validationService.getCachedWordCount();
            System.out.println("Validated words in cache: " + cachedBefore + "\n");

            // Test each word
            for (String word : testWords) {
                System.out.println("Testing word: \"" + word + "\"");
                System.out.println("─────────────────────────");

                boolean isValid = validationService.validateWord(word, testCategory);

                if (isValid) {
                    System.out.println("✅ Result: VALID");
                } else {
                    System.out.println("❌ Result: INVALID");
                }

                System.out.println();
            }

            // Display cache stats after
            int cachedAfter = validationService.getCachedWordCount();
            System.out.println("========================================");
            System.out.println("Cache updated: " + cachedBefore + " → " + cachedAfter +
                    " (+" + (cachedAfter - cachedBefore) + " new words)");
            System.out.println("========================================\n");

            // Test second run (should use cache)
            System.out.println("Re-testing \"France\" (should use cache):");
            System.out.println("─────────────────────────");
            long startTime = System.currentTimeMillis();
            boolean result = validationService.validateWord("France", testCategory);
            long endTime = System.currentTimeMillis();

            System.out.println("✅ Result: " + (result ? "VALID" : "INVALID"));
            System.out.println("⚡ Response time: " + (endTime - startTime) + "ms (from cache)");
            System.out.println("========================================\n");

            System.out.println("✅ Validation Test Complete!");

        } catch (Exception e) {
            System.out.println("❌ Error during validation test:");
            e.printStackTrace();
        }
    }
}
