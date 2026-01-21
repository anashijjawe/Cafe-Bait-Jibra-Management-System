package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class WarehouseDAO {

    public static Map<Integer, String> getAllWarehouses() {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = "SELECT WarehouseID, Name FROM Warehouse ORDER BY Name";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                map.put(rs.getInt("WarehouseID"), rs.getString("Name"));
            }
            return map;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load warehouses: " + e.getMessage(), e);
        }
    }

    public static Integer getMainWarehouseIdOrNull() {
        String sql = "SELECT WarehouseID FROM Warehouse WHERE Name='Main Warehouse' LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getInt("WarehouseID");
            return null;

        } catch (Exception e) {
            throw new RuntimeException("Failed to find Main Warehouse: " + e.getMessage(), e);
        }
    }
}
