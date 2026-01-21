package com.example.finalbaytjabraproject1111.model;

import java.time.LocalDate;

public class Customer {

    private int id;
    private String name;
    private String email;
    private String phone;
    private int loyaltyPoints;
    private LocalDate joinDate;

    public Customer(int id, String name, String email, String phone, int loyaltyPoints, LocalDate joinDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.loyaltyPoints = loyaltyPoints;
        this.joinDate = joinDate;
    }

    public Customer(String name, String email, String phone, int loyaltyPoints, LocalDate joinDate) {
        this(0, name, email, phone, loyaltyPoints, joinDate);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getLoyaltyPoints() { return loyaltyPoints; }
    public LocalDate getJoinDate() { return joinDate; }
}
