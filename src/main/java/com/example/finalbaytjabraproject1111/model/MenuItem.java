package com.example.finalbaytjabraproject1111.model;

public class MenuItem {
    private int id;
    private String name;
    private int categoryId;
    private String categoryName; // للعرض فقط (JOIN)
    private double price;
    private boolean available;

    public MenuItem(int id, String name, int categoryId, String categoryName, double price, boolean available) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.price = price;
        this.available = available;
    }

    public MenuItem(int id, String name, int categoryId, double price, boolean available) {
        this(id, name, categoryId, null, price, available);
    }

    public MenuItem(String name, int categoryId, double price, boolean available) {
        this(0, name, categoryId, null, price, available);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setPrice(double price) { this.price = price; }
    public void setAvailable(boolean available) { this.available = available; }
}
