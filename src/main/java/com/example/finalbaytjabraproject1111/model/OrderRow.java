package com.example.finalbaytjabraproject1111.model;

import java.time.LocalDateTime;

public class OrderRow {
    private int orderId;
    private LocalDateTime dateTime;
    private String customerName;
    private String orderStatus;
    private String paymentMethod;
    private String paymentStatus;
    private double totalAmount;

    public OrderRow(int orderId, LocalDateTime dateTime, String customerName,
                    String orderStatus, String paymentMethod, String paymentStatus, double totalAmount) {
        this.orderId = orderId;
        this.dateTime = dateTime;
        this.customerName = customerName;
        this.orderStatus = orderStatus;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.totalAmount = totalAmount;
    }

    public int getOrderId() { return orderId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public String getCustomerName() { return customerName; }
    public String getOrderStatus() { return orderStatus; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public double getTotalAmount() { return totalAmount; }
}
