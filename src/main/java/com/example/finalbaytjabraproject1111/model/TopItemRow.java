package com.example.finalbaytjabraproject1111.model;

public class TopItemRow {
    private final String itemName;
    private final int qty;
    private final double revenue;

    public TopItemRow(String itemName, int qty, double revenue) {
        this.itemName = itemName;
        this.qty = qty;
        this.revenue = revenue;
    }

    public String getItemName() { return itemName; }
    public int getQty() { return qty; }
    public double getRevenue() { return revenue; }
}
