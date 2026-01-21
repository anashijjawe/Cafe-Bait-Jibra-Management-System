package com.example.finalbaytjabraproject1111.util;

public class Session {
    private static String role;
    private static String currentFxml;
    public static void setRole(String r) { role = r; }
    public static String getRole() { return role; }

    public static boolean isManager() {
        return role != null && role.equalsIgnoreCase("MANAGER");
    }

    public static String dashboardFxml() {
        return isManager() ? "/manager_dashboard.fxml" : "/employee_dashboard.fxml";
    }

    public static String dashboardTitle() {
        return isManager() ? "Bayt Jabra System - MANAGER" : "Bayt Jabra System - EMPLOYEE";
    }

    public static void setCurrentFxml(String fxml) { currentFxml = fxml; }
    public static String getCurrentFxml() { return currentFxml; }

    public static void clear() {
        role = null;
        currentFxml = null;
    }
}
