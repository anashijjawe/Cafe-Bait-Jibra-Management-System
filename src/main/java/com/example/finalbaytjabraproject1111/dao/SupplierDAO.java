package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.Supplier;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SupplierDAO {

    public static List<Supplier> getAllSuppliers() {

        String sql = """
            SELECT s.SupplierID,
                   s.CompanyName,
                   s.ContactPerson,
                   s.Phone,
                   s.Email,
                   s.SupplyTypeID,
                   st.SupplyTypeName
            FROM Supplier s
            JOIN SupplierType st ON s.SupplyTypeID = st.SupplyTypeID
            WHERE s.IsActive = TRUE
            ORDER BY s.CompanyName
        """;

        List<Supplier> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Supplier s = new Supplier(
                        rs.getInt("SupplierID"),
                        rs.getString("CompanyName"),
                        rs.getString("ContactPerson"),
                        rs.getString("Phone"),
                        rs.getString("Email"),
                        rs.getInt("SupplyTypeID"),
                        rs.getString("SupplyTypeName")
                );
                list.add(s);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load suppliers: " + e.getMessage(), e);
        }

        return list;
    }

    public static Map<Integer, String> getSupplierChoices() {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = """
                SELECT s.SupplierID, s.CompanyName, t.SupplyTypeName
                FROM Supplier s
                JOIN SupplierType t ON s.SupplyTypeID = t.SupplyTypeID
                ORDER BY s.CompanyName
                """;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("SupplierID");
                String label = rs.getString("CompanyName") + " (" + rs.getString("SupplyTypeName") + ")";
                map.put(id, label);
            }
            return map;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load suppliers: " + e.getMessage(), e);
        }
    }


    public static void add(Supplier s) {

        String sql = """
            INSERT INTO Supplier (CompanyName, ContactPerson, Phone, Email, SupplyTypeID, IsActive)
            VALUES (?, ?, ?, ?, ?, TRUE)
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getCompanyName());
            ps.setString(2, s.getContactPerson());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getEmail());
            ps.setInt(5, s.getSupplyTypeId());

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to add supplier: " + e.getMessage(), e);
        }
    }


    public static void update(Supplier s) {

        String sql = """
            UPDATE Supplier
            SET CompanyName=?,
                ContactPerson=?,
                Phone=?,
                Email=?,
                SupplyTypeID=?
            WHERE SupplierID=?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getCompanyName());
            ps.setString(2, s.getContactPerson());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getEmail());
            ps.setInt(5, s.getSupplyTypeId());
            ps.setInt(6, s.getSupplierId());

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to update supplier: " + e.getMessage(), e);
        }
    }

    public static void delete(int supplierId) {

        String sql = "UPDATE Supplier SET IsActive = FALSE WHERE SupplierID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, supplierId);
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete supplier: " + e.getMessage(), e);
        }
    }
}
