package com.bacc.model;

import java.time.LocalDateTime;

/**
 * Word Model
 * 
 * Represents a validated word for a specific category
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class Word {

    private int id;
    private String content;
    private int categoryId;
    private boolean isValidated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Default constructor
     */
    public Word() {
    }

    /**
     * Constructor with essential parameters
     * 
     * @param content    word content
     * @param categoryId associated category ID
     */
    public Word(String content, int categoryId) {
        this.content = content;
        this.categoryId = categoryId;
        this.isValidated = false;
    }

    /**
     * Full constructor
     * 
     * @param id          word ID
     * @param content     word content
     * @param categoryId  associated category ID
     * @param isValidated validation status
     */
    public Word(int id, String content, int categoryId, boolean isValidated) {
        this.id = id;
        this.content = content;
        this.categoryId = categoryId;
        this.isValidated = isValidated;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public boolean isValidated() {
        return isValidated;
    }

    public void setValidated(boolean validated) {
        isValidated = validated;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Word{" +
                "id=" + id +
                ", content='" + content + '\'' +
                ", categoryId=" + categoryId +
                ", isValidated=" + isValidated +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Word word = (Word) o;
        return id == word.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
