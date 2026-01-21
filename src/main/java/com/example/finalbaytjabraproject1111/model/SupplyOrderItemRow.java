package com.example.finalbaytjabraproject1111.model;

public class SupplyOrderItemRow {

    private int menuItemId;
    private String itemName;
    private int qty;
    private double unitCost;

    public SupplyOrderItemRow(int menuItemId, String itemName, int qty, double unitCost) {
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.qty = qty;
        this.unitCost = unitCost;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public void setMenuItemId(int menuItemId) {
        this.menuItemId = menuItemId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getMenuItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(double unitCost) {
        this.unitCost = unitCost;
    }

    public double getSubtotal() {
        return qty * unitCost;
    }
}
