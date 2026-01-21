package com.example.finalbaytjabraproject1111.model;

public class StudyReservationRow {
    private final int orderId;
    private final String customerLabel;
    private final String roomTypeName;
    private final int roomId;
    private final String start;
    private final String end;
    private final double amount;

    public StudyReservationRow(int orderId, String customerLabel, String roomTypeName,
                               int roomId, String start, String end, double amount) {
        this.orderId = orderId;
        this.customerLabel = customerLabel;
        this.roomTypeName = roomTypeName;
        this.roomId = roomId;
        this.start = start;
        this.end = end;
        this.amount = amount;
    }

    public int getOrderId() { return orderId; }
    public String getCustomerLabel() { return customerLabel; }
    public String getRoomTypeName() { return roomTypeName; }
    public int getRoomId() { return roomId; }
    public String getStart() { return start; }
    public String getEnd() { return end; }
    public double getAmount() { return amount; }
}
