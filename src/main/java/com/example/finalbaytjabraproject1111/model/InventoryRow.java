package com.example.finalbaytjabraproject1111.model;

import java.time.LocalDateTime;

public class InventoryRow {
    private int menuItemId;
    private String itemName;
    private String categoryName;
    private double price;
    private boolean available;
    private int quantity;
    private LocalDateTime lastUpdated;

    public InventoryRow(int menuItemId, String itemName, String categoryName,
                        double price, boolean available, int quantity, LocalDateTime lastUpdated) {
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.categoryName = categoryName;
        this.price = price;
        this.available = available;
        this.quantity = quantity;
        this.lastUpdated = lastUpdated;
    }

    public int getMenuItemId() { return menuItemId; }
    public String getItemName() { return itemName; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return available; }
    public int getQuantity() { return quantity; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }

    public void setQuantity(int quantity) { this.quantity = quantity; }
}
