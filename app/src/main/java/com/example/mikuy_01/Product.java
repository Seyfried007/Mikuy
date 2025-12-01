package com.example.mikuy_01;

public class Product {
    private String name;
    private String description;
    private double price;
    private String rating;
    private String tag;
    private String imageName;
    private String category; // New field for categorization

    // Constructor vacío requerido para Firestore
    public Product() {}

    public Product(String name, String description, double price, String rating, String tag, String imageName, String category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.rating = rating;
        this.tag = tag;
        this.imageName = imageName;
        this.category = category;
    }

    // Getters y Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
