package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.MenuItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MenuItemDAO {

    private static void debugSchema(Connection con) {
        try {
            String dbName;
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT DATABASE()")) {
                rs.next();
                dbName = rs.getString(1);
            }

            System.out.println("========================================");
            System.out.println("[DEBUG] Connected DB = " + dbName);
            System.out.println("[DEBUG] Columns in MenuItem:");
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SHOW COLUMNS FROM MenuItem")) {
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("Field"));
                }
            }
            System.out.println("========================================");

        } catch (Exception e) {
            System.out.println("[DEBUG] debugSchema failed: " + e.getMessage());
        }
    }

    public static void add(MenuItem m) {
        String sql = """
                INSERT INTO MenuItem (Name, CategoryID, Price, IsAvailable)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection()) {

            debugSchema(con);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m.getName());
                ps.setInt(2, m.getCategoryId());
                ps.setDouble(3, m.getPrice());
                ps.setBoolean(4, m.isAvailable());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to add menu item: " + e.getMessage(), e);
        }
    }

    public static void update(MenuItem m) {
        String sql = """
                UPDATE MenuItem
                SET Name=?, CategoryID=?, Price=?, IsAvailable=?
                WHERE MenuItemID=?
                """;

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, m.getName());
                ps.setInt(2, m.getCategoryId());
                ps.setDouble(3, m.getPrice());
                ps.setBoolean(4, m.isAvailable());
                ps.setInt(5, m.getId());
                ps.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update menu item: " + e.getMessage(), e);
        }
    }

    public static void delete(int id) {
        String sql = "DELETE FROM MenuItem WHERE MenuItemID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete menu item: " + e.getMessage(), e);
        }
    }

    public static List<MenuItem> getAll() {
        List<MenuItem> list = new ArrayList<>();

        String sql = """
                SELECT m.MenuItemID, m.Name, m.CategoryID, c.CategoryName, m.Price, m.IsAvailable
                FROM MenuItem m
                JOIN MenuCategory c ON m.CategoryID = c.CategoryID
                ORDER BY m.MenuItemID DESC
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new MenuItem(
                        rs.getInt("MenuItemID"),
                        rs.getString("Name"),
                        rs.getInt("CategoryID"),
                        rs.getString("CategoryName"),
                        rs.getDouble("Price"),
                        rs.getBoolean("IsAvailable")
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load menu items: " + e.getMessage(), e);
        }

        return list;
    }

    public static Map<Integer, String> getAvailableMenuItemChoices() {
        Map<Integer, String> map = new LinkedHashMap<>();

        String sql = """
                SELECT m.MenuItemID, m.Name, c.CategoryName, m.Price
                FROM MenuItem m
                JOIN MenuCategory c ON m.CategoryID = c.CategoryID
                WHERE m.IsAvailable = TRUE
                ORDER BY c.CategoryName, m.Name
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("MenuItemID");
                String name = rs.getString("Name");
                String cat = rs.getString("CategoryName");
                double price = rs.getDouble("Price");

                String label = name + " - " + cat + " - " + String.format("%.2f", price);
                map.put(id, label);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load available menu items: " + e.getMessage(), e);
        }

        return map;
    }

    public static Map<Integer, String> getAllMenuItemChoices() {
        Map<Integer, String> map = new LinkedHashMap<>();

        String sql = """
                SELECT m.MenuItemID, m.Name, c.CategoryName, m.Price, m.IsAvailable
                FROM MenuItem m
                JOIN MenuCategory c ON m.CategoryID = c.CategoryID
                ORDER BY c.CategoryName, m.Name
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("MenuItemID");
                String name = rs.getString("Name");
                String cat = rs.getString("CategoryName");
                double price = rs.getDouble("Price");
                boolean avail = rs.getBoolean("IsAvailable");

                String label = name + " - " + cat + " - " + String.format("%.2f", price)
                        + (avail ? "" : " (UNAVAILABLE)");
                map.put(id, label);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load menu items: " + e.getMessage(), e);
        }

        return map;
    }
}
