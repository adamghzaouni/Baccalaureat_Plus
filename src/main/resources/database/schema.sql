-- =====================================================
-- Baccalauréat+ Database Schema
-- =====================================================

-- Create database
CREATE DATABASE IF NOT EXISTS baccalaureat_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE baccalaureat_db;

-- =====================================================
-- Table: categories
-- Stores game categories (e.g., Country, Animal, etc.)
-- =====================================================
CREATE TABLE IF NOT EXISTS categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Table: words
-- Stores validated words for each category
-- =====================================================
CREATE TABLE IF NOT EXISTS words (
    id INT AUTO_INCREMENT PRIMARY KEY,
    content VARCHAR(255) NOT NULL,
    category_id INT NOT NULL,
    is_validated BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign key constraint
    CONSTRAINT fk_words_category
        FOREIGN KEY (category_id) 
        REFERENCES categories(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    
    -- Unique constraint: prevent duplicate words in same category
    CONSTRAINT uq_word_category UNIQUE (content, category_id),
    
    -- Indexes for performance
    INDEX idx_word_content (content),
    INDEX idx_word_category (category_id),
    INDEX idx_word_validated (is_validated)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================
-- Insert default categories
-- =====================================================
INSERT INTO categories (name) VALUES
    ('Pays'),           -- Country
    ('Animal'),         -- Animal
    ('Prénom'),         -- First Name
    ('Métier'),         -- Profession
    ('Fruit/Légume'),   -- Fruit/Vegetable
    ('Ville'),          -- City
    ('Marque'),         -- Brand
    ('Objet')           -- Object
ON DUPLICATE KEY UPDATE name=name;

-- =====================================================
-- Sample data for testing (Optional)
-- =====================================================
-- Uncomment to insert sample validated words
/*
INSERT INTO words (content, category_id, is_validated) VALUES
    ('France', (SELECT id FROM categories WHERE name = 'Pays'), TRUE),
    ('Allemagne', (SELECT id FROM categories WHERE name = 'Pays'), TRUE),
    ('Aigle', (SELECT id FROM categories WHERE name = 'Animal'), TRUE),
    ('Antilope', (SELECT id FROM categories WHERE name = 'Animal'), TRUE),
    ('Alice', (SELECT id FROM categories WHERE name = 'Prénom'), TRUE),
    ('Antoine', (SELECT id FROM categories WHERE name = 'Prénom'), TRUE)
ON DUPLICATE KEY UPDATE content=content;
*/
