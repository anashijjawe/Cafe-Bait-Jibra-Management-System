package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.ReportServiceRow;
import com.example.finalbaytjabraproject1111.model.TopCustomerRow;
import com.example.finalbaytjabraproject1111.model.TopItemRow;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportsDAO {

    private static LocalDate defaultFrom() { return LocalDate.now().minusDays(30); }
    private static LocalDate defaultTo()   { return LocalDate.now(); }
    private static int defaultLimit()      { return 10; }

    public static List<ReportServiceRow> getRevenueByService() {
        return getServiceSummary(defaultFrom(), defaultTo());
    }

    public static List<TopCustomerRow> getTopCustomers() {
        return getTopCustomers(defaultFrom(), defaultTo(), defaultLimit());
    }

    public static List<TopItemRow> getTopItems() {
        return getTopCafeItems(defaultFrom(), defaultTo(), defaultLimit());
    }


    public static double getTotalRevenuePaid(LocalDate from, LocalDate to) {
        String sql = """
            SELECT COALESCE(SUM(p.Amount),0) AS total
            FROM Payment p
            JOIN Orders o ON o.OrderID = p.OrderID
            JOIN PaymentStatus ps ON ps.PaymentStatusID = p.PaymentStatusID
            WHERE ps.PaymentStatusName = 'PAID'
              AND o.OrderDateTime >= ? 
              AND o.OrderDateTime <  ?
        """;

        return querySingleDouble(sql, from, to);
    }

    public static double getRevenuePaidByService(String serviceName, LocalDate from, LocalDate to) {
        String sql = """
            SELECT COALESCE(SUM(p.Amount),0) AS total
            FROM Payment p
            JOIN Orders o ON o.OrderID = p.OrderID
            JOIN PaymentStatus ps ON ps.PaymentStatusID = p.PaymentStatusID
            JOIN ServiceType st ON st.ServiceTypeID = o.ServiceTypeID
            WHERE ps.PaymentStatusName = 'PAID'
              AND st.ServiceName = ?
              AND o.OrderDateTime >= ? 
              AND o.OrderDateTime <  ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, serviceName);
            ps.setTimestamp(2, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("total");
                return 0;
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed revenue by service: " + e.getMessage(), e);
        }
    }

    public static List<ReportServiceRow> getServiceSummary(LocalDate from, LocalDate to) {
        List<ReportServiceRow> list = new ArrayList<>();

        String sql = """
            SELECT st.ServiceName,
                   COUNT(DISTINCT o.OrderID) AS ordersCount,
                   COALESCE(SUM(CASE WHEN ps.PaymentStatusName='PAID' THEN p.Amount ELSE 0 END),0) AS revenuePaid
            FROM ServiceType st
            LEFT JOIN Orders o ON o.ServiceTypeID = st.ServiceTypeID
                 AND o.OrderDateTime >= ?
                 AND o.OrderDateTime <  ?
            LEFT JOIN Payment p ON p.OrderID = o.OrderID
            LEFT JOIN PaymentStatus ps ON ps.PaymentStatusID = p.PaymentStatusID
            GROUP BY st.ServiceName
            ORDER BY revenuePaid DESC
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new ReportServiceRow(
                            rs.getString("ServiceName"),
                            rs.getInt("ordersCount"),
                            rs.getDouble("revenuePaid")
                    ));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed service summary: " + e.getMessage(), e);
        }

        return list;
    }

    public static List<TopItemRow> getTopCafeItems(LocalDate from, LocalDate to, int limit) {
        List<TopItemRow> list = new ArrayList<>();

        String sql = """
            SELECT mi.Name AS itemName,
                   SUM(coi.Quantity) AS qty,
                   COALESCE(SUM(coi.Quantity * mi.Price),0) AS revenue
            FROM Orders o
            JOIN ServiceType st ON st.ServiceTypeID = o.ServiceTypeID
            JOIN CafeOrderItem coi ON coi.OrderID = o.OrderID
            JOIN MenuItem mi ON mi.MenuItemID = coi.MenuItemID
            WHERE st.ServiceName='CAFE'
              AND o.OrderDateTime >= ?
              AND o.OrderDateTime <  ?
            GROUP BY mi.MenuItemID, mi.Name
            ORDER BY qty DESC
            LIMIT ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            ps.setInt(3, Math.max(1, limit));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopItemRow(
                            rs.getString("itemName"),
                            rs.getInt("qty"),
                            rs.getDouble("revenue")
                    ));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed top cafe items: " + e.getMessage(), e);
        }

        return list;
    }

    public static List<TopCustomerRow> getTopCustomers(LocalDate from, LocalDate to, int limit) {
        List<TopCustomerRow> list = new ArrayList<>();

        String sql = """
            SELECT c.Name AS customerName,
                   c.Phone AS phone,
                   COUNT(DISTINCT o.OrderID) AS ordersCount,
                   COALESCE(SUM(CASE WHEN ps.PaymentStatusName='PAID' THEN p.Amount ELSE 0 END),0) AS totalSpent
            FROM Customer c
            LEFT JOIN Orders o ON o.CustomerID = c.CustomerID
                 AND o.OrderDateTime >= ?
                 AND o.OrderDateTime <  ?
            LEFT JOIN Payment p ON p.OrderID = o.OrderID
            LEFT JOIN PaymentStatus ps ON ps.PaymentStatusID = p.PaymentStatusID
            GROUP BY c.CustomerID, c.Name, c.Phone
            ORDER BY totalSpent DESC
            LIMIT ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            ps.setInt(3, Math.max(1, limit));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TopCustomerRow(
                            rs.getString("customerName"),
                            rs.getString("phone"),
                            rs.getInt("ordersCount"),
                            rs.getDouble("totalSpent")
                    ));
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed top customers: " + e.getMessage(), e);
        }

        return list;
    }

    private static double querySingleDouble(String sql, LocalDate from, LocalDate to) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
                return 0;
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed query: " + e.getMessage(), e);
        }
    }
}
