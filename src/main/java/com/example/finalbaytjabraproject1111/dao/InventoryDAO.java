package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.InventoryRow;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    public static int getMainWarehouseId() {
        String sql = "SELECT WarehouseID FROM Warehouse WHERE Name = 'Main Warehouse' LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to resolve Main Warehouse: " + e.getMessage(), e);
        }
        throw new RuntimeException("Main Warehouse not found. Make sure it exists in Warehouse table.");
    }

    public static void ensureRow(int warehouseId, int menuItemId) {
        String sql = """
            INSERT INTO Inventory (WarehouseID, MenuItemID, Quantity)
            VALUES (?, ?, 0)
            ON DUPLICATE KEY UPDATE Quantity = Quantity
        """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, warehouseId);
            ps.setInt(2, menuItemId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to ensure inventory row: " + e.getMessage(), e);
        }
    }

    public static List<InventoryRow> loadMainWarehouseInventory(
            String search, Integer categoryIdOrNull, boolean onlyAvailable) {

        int whId = getMainWarehouseId();

        StringBuilder sb = new StringBuilder();
        sb.append("""
            SELECT m.MenuItemID,
                   m.Name AS ItemName,
                   c.CategoryName,
                   m.Price,
                   m.IsAvailable,
                   COALESCE(i.Quantity, 0) AS Qty
            FROM MenuItem m
            JOIN MenuCategory c ON m.CategoryID = c.CategoryID
            LEFT JOIN Inventory i
                ON i.WarehouseID = ? AND i.MenuItemID = m.MenuItemID
            WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();
        params.add(whId);

        if (onlyAvailable) {
            sb.append(" AND m.IsAvailable = TRUE ");
        }

        if (categoryIdOrNull != null) {
            sb.append(" AND m.CategoryID = ? ");
            params.add(categoryIdOrNull);
        }

        if (search != null && !search.trim().isEmpty()) {
            sb.append(" AND (m.Name LIKE ? OR c.CategoryName LIKE ?) ");
            String s = "%" + search.trim() + "%";
            params.add(s);
            params.add(s);
        }

        sb.append(" ORDER BY c.CategoryName, m.Name ");

        List<InventoryRow> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sb.toString())) {

            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
                else ps.setString(i + 1, String.valueOf(p));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new InventoryRow(
                            rs.getInt("MenuItemID"),
                            rs.getString("ItemName"),
                            rs.getString("CategoryName"),
                            rs.getDouble("Price"),
                            rs.getBoolean("IsAvailable"),
                            rs.getInt("Qty"),
                            (LocalDateTime) null // if you later add LastUpdated, we fill it here
                    ));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load inventory: " + e.getMessage(), e);
        }

        return list;
    }

    public static void setQuantityMainWarehouse(int menuItemId, int newQty) {
        if (newQty < 0) throw new RuntimeException("Quantity cannot be negative.");

        int whId = getMainWarehouseId();
        ensureRow(whId, menuItemId);

        String sql = "UPDATE Inventory SET Quantity=? WHERE WarehouseID=? AND MenuItemID=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, newQty);
            ps.setInt(2, whId);
            ps.setInt(3, menuItemId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to set quantity: " + e.getMessage(), e);
        }
    }

    public static void adjustQuantityMainWarehouse(int menuItemId, int delta) {
        int whId = getMainWarehouseId();
        ensureRow(whId, menuItemId);

        // prevent negative
        String sql = """
            UPDATE Inventory
            SET Quantity = GREATEST(0, Quantity + ?)
            WHERE WarehouseID=? AND MenuItemID=?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, delta);
            ps.setInt(2, whId);
            ps.setInt(3, menuItemId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to adjust quantity: " + e.getMessage(), e);
        }
    }
}
