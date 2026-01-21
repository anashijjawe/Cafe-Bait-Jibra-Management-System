package com.example.finalbaytjabraproject1111.model;

public class CartRow {
    private int menuItemId;
    private String itemName;
    private double price;
    private int qty;

    public CartRow(int menuItemId, String itemName, double price, int qty) {
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.price = price;
        this.qty = qty;
    }

    public int getMenuItemId() { return menuItemId; }
    public String getItemName() { return itemName; }
    public double getPrice() { return price; }
    public int getQty() { return qty; }
    public double getSubtotal() { return price * qty; }

    public void setQty(int qty) { this.qty = qty; }
}
