package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.Customer;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomerDAO {

    public static void addCustomer(Customer c) {

        String sql = """
                INSERT INTO Customer (Name, Email, Phone, JoinDate, LoyaltyPoints)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, emptyToNull(c.getEmail()));
            ps.setString(3, emptyToNull(c.getPhone()));

            LocalDate joinDate = (c.getJoinDate() != null) ? c.getJoinDate() : LocalDate.now();
            ps.setDate(4, Date.valueOf(joinDate));

            ps.setInt(5, c.getLoyaltyPoints());

            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new RuntimeException("Email or phone already exists.", dup);
        } catch (Exception e) {
            throw new RuntimeException("Failed to add customer.", e);
        }
    }

    public static void updateCustomer(Customer c) {

        String sql = """
                UPDATE Customer
                SET Name=?, Email=?, Phone=?, JoinDate=?, LoyaltyPoints=?
                WHERE CustomerID=?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, emptyToNull(c.getEmail()));
            ps.setString(3, emptyToNull(c.getPhone()));

            LocalDate joinDate = (c.getJoinDate() != null) ? c.getJoinDate() : LocalDate.now();
            ps.setDate(4, Date.valueOf(joinDate));

            ps.setInt(5, c.getLoyaltyPoints());
            ps.setInt(6, c.getId());

            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException dup) {
            throw new RuntimeException("Email or phone already exists.", dup);
        } catch (Exception e) {
            throw new RuntimeException("Failed to update customer.", e);
        }
    }

    public static void deleteCustomer(int id) {

        String sql = "DELETE FROM Customer WHERE CustomerID=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to delete customer.", e);
        }
    }

    public static List<Customer> getAllCustomers() {

        List<Customer> list = new ArrayList<>();

        String sql = """
                SELECT CustomerID, Name, Email, Phone, JoinDate, LoyaltyPoints
                FROM Customer
                ORDER BY CustomerID DESC
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Date jd = rs.getDate("JoinDate");
                LocalDate joinDate = (jd != null) ? jd.toLocalDate() : null;

                list.add(new Customer(
                        rs.getInt("CustomerID"),
                        rs.getString("Name"),
                        rs.getString("Email"),
                        rs.getString("Phone"),
                        rs.getInt("LoyaltyPoints"),
                        joinDate
                ));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch customers.", e);
        }

        return list;
    }

    public static Map<Integer, String> getCustomerChoices() {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = """
                SELECT CustomerID, Name, Phone
                FROM Customer
                ORDER BY Name
                """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("CustomerID");
                String name = rs.getString("Name");
                String phone = rs.getString("Phone");
                String label = name + (phone != null ? " (" + phone + ")" : "");
                map.put(id, label);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load customers: " + e.getMessage(), e);
        }

        return map;
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.isEmpty() ? null : s;
    }
}
