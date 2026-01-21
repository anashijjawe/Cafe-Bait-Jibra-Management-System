package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;

public class PrintingOrderDAO {

    public static int createPrintingOrder(
            int customerId,
            Integer employeeIdOrNull,
            int pageCount,
            int paperTypeId,
            int colorOptionId,
            boolean binding,
            LocalDateTime pickupTime,
            double amount,
            String paymentMethodName
    ) {

        String insertOrder = """
                INSERT INTO Orders (CustomerID, EmployeeID, ServiceTypeID, StatusID)
                VALUES (?, ?,
                    (SELECT ServiceTypeID FROM ServiceType WHERE ServiceName='PRINTING'),
                    (SELECT StatusID FROM OrderStatus WHERE StatusName='COMPLETED')
                )
                """;

        String insertPrinting = """
                INSERT INTO PrintingOrder (OrderID, PageCount, PaperTypeID, ColorOptionID, Binding, PickupTime)
                VALUES (?, ?, ?, ?, ?, ?)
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

            try (PreparedStatement ps = con.prepareStatement(insertPrinting)) {
                ps.setInt(1, orderId);
                ps.setInt(2, pageCount);
                ps.setInt(3, paperTypeId);
                ps.setInt(4, colorOptionId);
                ps.setBoolean(5, binding);

                if (pickupTime == null) ps.setNull(6, Types.TIMESTAMP);
                else ps.setTimestamp(6, Timestamp.valueOf(pickupTime));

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
            throw new RuntimeException("Failed to create printing order: " + e.getMessage(), e);
        }
    }
}
