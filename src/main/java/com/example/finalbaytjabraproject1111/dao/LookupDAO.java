package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;

public class LookupDAO {

    private static Map<Integer, String> mapIntString(String sql, String idCol, String nameCol) {
        Map<Integer, String> map = new LinkedHashMap<>();
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                map.put(rs.getInt(idCol), rs.getString(nameCol));
            }
            return map;

        } catch (Exception e) {
            throw new RuntimeException("Lookup failed: " + e.getMessage(), e);
        }
    }

    public static Map<Integer, String> getRoles() {
        return mapIntString(
                "SELECT RoleID, RoleName FROM Role ORDER BY RoleName",
                "RoleID", "RoleName"
        );
    }

    public static Map<Integer, String> getMenuCategories() {
        return mapIntString(
                "SELECT CategoryID, CategoryName FROM MenuCategory ORDER BY CategoryName",
                "CategoryID", "CategoryName"
        );
    }

    public static Map<Integer, String> getSupplierTypes() {
        return mapIntString(
                "SELECT SupplyTypeID, SupplyTypeName FROM SupplierType ORDER BY SupplyTypeName",
                "SupplyTypeID", "SupplyTypeName"
        );
    }

    public static Map<Integer, String> getPaperTypes() {
        return mapIntString(
                "SELECT PaperTypeID, PaperTypeName FROM PaperType ORDER BY PaperTypeName",
                "PaperTypeID", "PaperTypeName"
        );
    }

    public static Map<Integer, String> getColorOptions() {
        return mapIntString(
                "SELECT ColorOptionID, ColorOptionName FROM ColorOption ORDER BY ColorOptionName",
                "ColorOptionID", "ColorOptionName"
        );
    }

    public static List<String> getSupplyStatusNames() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT SupplyStatusName FROM SupplyOrderStatus ORDER BY SupplyStatusID";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) list.add(rs.getString("SupplyStatusName"));
            return list;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load supply statuses: " + e.getMessage(), e);
        }
    }
}
