package com.example.finalbaytjabraproject1111.model;

public class ReportServiceRow {
    private final String serviceName;
    private final int ordersCount;
    private final double revenue;

    public ReportServiceRow(String serviceName, int ordersCount, double revenue) {
        this.serviceName = serviceName;
        this.ordersCount = ordersCount;
        this.revenue = revenue;
    }

    public String getServiceName() { return serviceName; }
    public int getOrdersCount() { return ordersCount; }
    public double getRevenue() { return revenue; }
}
