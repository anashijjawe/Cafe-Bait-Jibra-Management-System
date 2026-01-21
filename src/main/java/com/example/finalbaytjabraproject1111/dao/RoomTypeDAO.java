package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class RoomTypeDAO {

    public static Map<Integer, String> getRoomTypeChoices() {
        Map<Integer, String> map = new LinkedHashMap<>();

        String sql = """
                SELECT RoomTypeID, RoomTypeName, HourlyRate
                FROM RoomType
                ORDER BY RoomTypeName
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("RoomTypeID");
                String name = rs.getString("RoomTypeName");
                double rate = rs.getDouble("HourlyRate");
                map.put(id, name + " (" + rate + "/hr)");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load room types: " + e.getMessage(), e);
        }

        return map;
    }

    public static double getHourlyRate(int roomTypeId) {
        String sql = "SELECT HourlyRate FROM RoomType WHERE RoomTypeID=" + roomTypeId;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getDouble("HourlyRate");
            return 0;

        } catch (Exception e) {
            throw new RuntimeException("Failed to get hourly rate: " + e.getMessage(), e);
        }
    }
}
