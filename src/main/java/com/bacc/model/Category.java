package com.bacc.model;

/**
 * Category Model
 * 
 * Represents a game category (e.g., Country, Animal, Profession)
 * 
 * @author Baccalauréat+ Team
 * @version 1.0
 */
public class Category {

    private int id;
    private String name;

    /**
     * Default constructor
     */
    public Category() {
    }

    /**
     * Constructor with parameters
     * 
     * @param id   category ID
     * @param name category name
     */
    public Category(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Category category = (Category) o;
        return id == category.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
