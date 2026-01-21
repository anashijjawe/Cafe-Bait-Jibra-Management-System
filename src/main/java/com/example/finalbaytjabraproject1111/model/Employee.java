package com.example.finalbaytjabraproject1111.model;

import java.time.LocalDate;

public class Employee {
    private int id;
    private String name;
    private int roleId;
    private String roleName;
    private Double salary;
    private LocalDate hireDate;
    private boolean active;

    public Employee(String name, int roleId, Double salary, LocalDate hireDate, boolean active) {
        this.name = name;
        this.roleId = roleId;
        this.salary = salary;
        this.hireDate = hireDate;
        this.active = active;
    }

    public Employee(int id, String name, int roleId, String roleName, Double salary, LocalDate hireDate, boolean active) {
        this.id = id;
        this.name = name;
        this.roleId = roleId;
        this.roleName = roleName;
        this.salary = salary;
        this.hireDate = hireDate;
        this.active = active;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getRoleId() { return roleId; }
    public String getRoleName() { return roleName; }
    public Double getSalary() { return salary; }
    public LocalDate getHireDate() { return hireDate; }
    public boolean isActive() { return active; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setRoleId(int roleId) { this.roleId = roleId; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public void setSalary(Double salary) { this.salary = salary; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public void setActive(boolean active) { this.active = active; }
}
