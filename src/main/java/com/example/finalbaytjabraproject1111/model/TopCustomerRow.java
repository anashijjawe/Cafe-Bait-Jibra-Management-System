package com.example.finalbaytjabraproject1111.model;

public class TopCustomerRow {
    private final String customerName;
    private final String phone;
    private final int ordersCount;
    private final double totalSpent;

    public TopCustomerRow(String customerName, String phone, int ordersCount, double totalSpent) {
        this.customerName = customerName;
        this.phone = phone;
        this.ordersCount = ordersCount;
        this.totalSpent = totalSpent;
    }

    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public int getOrdersCount() { return ordersCount; }
    public double getTotalSpent() { return totalSpent; }
}
