package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.StudyReservationRow;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class StudyReservationDAO {

    public static Integer findAvailableRoom(int roomTypeId, LocalDateTime start, LocalDateTime end) {

        String sql = """
            SELECT r.RoomID
            FROM StudyRoom r
            WHERE r.RoomTypeID = ?
              AND r.IsAvailable = TRUE
              AND NOT EXISTS (
                SELECT 1
                FROM StudyReservation s
                WHERE s.RoomID = r.RoomID
                  AND (s.StartSession < ? AND s.EndSession > ?)
              )
            ORDER BY r.RoomID
            LIMIT 1
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, roomTypeId);
            ps.setTimestamp(2, Timestamp.valueOf(end));
            ps.setTimestamp(3, Timestamp.valueOf(start));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("RoomID");
            }
            return null;

        } catch (Exception e) {
            throw new RuntimeException("Failed to check room availability: " + e.getMessage(), e);
        }
    }

    public static int createStudyReservation(int customerId, Integer employeeIdOrNull,
                                             int roomId, LocalDateTime start, LocalDateTime end,
                                             double amount, String paymentMethodName) {

        String insertOrder = """
            INSERT INTO Orders (CustomerID, EmployeeID, ServiceTypeID, StatusID)
            VALUES (?, ?,
              (SELECT ServiceTypeID FROM ServiceType WHERE ServiceName='STUDY'),
              (SELECT StatusID FROM OrderStatus WHERE StatusName='COMPLETED')
            )
        """;

        String insertReservation = """
            INSERT INTO StudyReservation (OrderID, RoomID, StartSession, EndSession)
            VALUES (?, ?, ?, ?)
        """;

        String insertPayment = """
            INSERT INTO Payment (OrderID, Amount, MethodID, PaymentStatusID)
            VALUES (?, ?,
              (SELECT MethodID FROM PaymentMethod WHERE MethodName=?),
              (SELECT PaymentStatusID FROM PaymentStatus WHERE PaymentStatusName='PAID')
            )
        """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            int orderId;

            try (PreparedStatement ps = con.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);

                if (employeeIdOrNull == null) ps.setNull(2, Types.INTEGER);
                else ps.setInt(2, employeeIdOrNull);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new RuntimeException("Failed to create order (no ID).");
                    orderId = keys.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertReservation)) {
                ps.setInt(1, orderId);
                ps.setInt(2, roomId);
                ps.setTimestamp(3, Timestamp.valueOf(start));
                ps.setTimestamp(4, Timestamp.valueOf(end));
                ps.executeUpdate();
            }

            try (PreparedStatement ps = con.prepareStatement(insertPayment)) {
                ps.setInt(1, orderId);
                ps.setDouble(2, amount);
                ps.setString(3, paymentMethodName == null ? "CASH" : paymentMethodName);
                ps.executeUpdate();
            }

            con.commit();
            return orderId;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create study reservation: " + e.getMessage(), e);
        }
    }

    public static List<StudyReservationRow> getRecentReservations() {
        List<StudyReservationRow> list = new ArrayList<>();

        String sql = """
            SELECT o.OrderID,
                   CONCAT(c.Name, IFNULL(CONCAT(' (', c.Phone, ')'), '')) AS CustomerLabel,
                   rt.RoomTypeName,
                   s.RoomID,
                   DATE_FORMAT(s.StartSession, '%Y-%m-%d %H:%i') AS StartStr,
                   DATE_FORMAT(s.EndSession, '%Y-%m-%d %H:%i') AS EndStr,
                   p.Amount
            FROM StudyReservation s
            JOIN Orders o ON s.OrderID = o.OrderID
            JOIN Customer c ON o.CustomerID = c.CustomerID
            JOIN StudyRoom r ON s.RoomID = r.RoomID
            JOIN RoomType rt ON r.RoomTypeID = rt.RoomTypeID
            LEFT JOIN Payment p ON p.OrderID = o.OrderID
            WHERE o.ServiceTypeID = (SELECT ServiceTypeID FROM ServiceType WHERE ServiceName='STUDY')
            ORDER BY o.OrderID DESC
            LIMIT 50
        """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new StudyReservationRow(
                        rs.getInt("OrderID"),
                        rs.getString("CustomerLabel"),
                        rs.getString("RoomTypeName"),
                        rs.getInt("RoomID"),
                        rs.getString("StartStr"),
                        rs.getString("EndStr"),
                        rs.getDouble("Amount")
                ));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load reservations: " + e.getMessage(), e);
        }

        return list;
    }
}
