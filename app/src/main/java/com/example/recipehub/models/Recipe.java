package com.example.recipehub.models;

import java.io.Serializable;

public class Recipe implements Serializable {
    private String id;
    private String title;
    private String description;
    private String ingredients;
    private String steps;
    private String imageUrl;
    private String ownerEmail;
    private String ownerId;
    private String category;
    private long createdAt;

    public Recipe() {}

    public Recipe(String id, String title, String description, String ingredients,
                  String steps, String imageUrl, String ownerEmail, String ownerId,
                  String category, long createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
        this.imageUrl = imageUrl;
        this.ownerEmail = ownerEmail;
        this.ownerId = ownerId;
        this.category = category;
        this.createdAt = createdAt;
    }

    public Recipe(String id, String title, String description, String ingredients,
                  String steps, String imageUrl, String ownerEmail, String ownerId, String category) {
        this(id, title, description, ingredients, steps, imageUrl, ownerEmail, ownerId, category, System.currentTimeMillis());
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getOwnerEmail() { return ownerEmail; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }

    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getShortDescription() {
        if (description == null) return "";
        return description.length() > 80 ? description.substring(0, 80) + "..." : description;
    }
}
