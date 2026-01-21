package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.CartRow;
import com.example.finalbaytjabraproject1111.model.OrderRow;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    public static List<OrderRow> getCafeOrders() {
        List<OrderRow> list = new ArrayList<>();

        String sql = """
            SELECT
                o.OrderID,
                o.OrderDateTime,
                c.Name AS CustomerName,
                os.StatusName AS OrderStatus,
                pm.MethodName AS PaymentMethod,
                ps.PaymentStatusName AS PaymentStatus,
                COALESCE(p.Amount, 0) AS TotalAmount
            FROM Orders o
            JOIN Customer c       ON o.CustomerID = c.CustomerID
            JOIN OrderStatus os   ON o.StatusID = os.StatusID
            LEFT JOIN Payment p   ON p.OrderID = o.OrderID
            LEFT JOIN PaymentMethod pm ON p.MethodID = pm.MethodID
            LEFT JOIN PaymentStatus ps ON p.PaymentStatusID = ps.PaymentStatusID
            WHERE o.ServiceTypeID = (SELECT ServiceTypeID FROM ServiceType WHERE ServiceName='CAFE')
            ORDER BY o.OrderID DESC
        """;

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("OrderID");
                Timestamp ts = rs.getTimestamp("OrderDateTime");
                LocalDateTime dt = (ts == null) ? null : ts.toLocalDateTime();

                list.add(new OrderRow(
                        id,
                        dt,
                        rs.getString("CustomerName"),
                        rs.getString("OrderStatus"),
                        rs.getString("PaymentMethod"),
                        rs.getString("PaymentStatus"),
                        rs.getDouble("TotalAmount")
                ));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to load cafe orders: " + e.getMessage(), e);
        }

        return list;
    }


    public static int createCafeOrder(int customerId, Integer employeeIdOrNull,
                                      List<CartRow> cart, String paymentMethodName) {

        if (customerId <= 0) throw new RuntimeException("Invalid customer.");
        if (cart == null || cart.isEmpty()) throw new RuntimeException("Cart is empty.");

        String method = (paymentMethodName == null ? "CASH" : paymentMethodName.trim().toUpperCase());
        if (!method.equals("CASH") && !method.equals("CARD")) method = "CASH";

        double total = 0;
        for (CartRow r : cart) {
            if (r == null) throw new RuntimeException("Cart item is null.");
            if (r.getMenuItemId() <= 0) throw new RuntimeException("Invalid menu item in cart.");
            if (r.getQty() <= 0) throw new RuntimeException("Invalid quantity in cart.");
            if (r.getPrice() < 0) throw new RuntimeException("Invalid price in cart.");
            total += r.getSubtotal();
        }

        String insertOrder = """
            INSERT INTO Orders (CustomerID, EmployeeID, ServiceTypeID, StatusID)
            VALUES (?, ?,
              (SELECT ServiceTypeID FROM ServiceType WHERE ServiceName='CAFE'),
              (SELECT StatusID FROM OrderStatus WHERE StatusName='COMPLETED')
            )
        """;

        String insertItem = """
            INSERT INTO CafeOrderItem (OrderID, MenuItemID, Quantity)
            VALUES (?, ?, ?)
        """;

        String insertPayment = """
            INSERT INTO Payment (OrderID, Amount, MethodID, PaymentStatusID)
            VALUES (?, ?,
              (SELECT MethodID FROM PaymentMethod WHERE MethodName=?),
              (SELECT PaymentStatusID FROM PaymentStatus WHERE PaymentStatusName='PAID')
            )
        """;

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            int orderId;

            try (PreparedStatement ps = con.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);

                if (employeeIdOrNull == null) ps.setNull(2, Types.INTEGER);
                else ps.setInt(2, employeeIdOrNull);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new RuntimeException("Failed to create order (no generated ID).");
                    orderId = keys.getInt(1);
                }
            }

            try (PreparedStatement psItem = con.prepareStatement(insertItem)) {
                for (CartRow r : cart) {
                    psItem.setInt(1, orderId);
                    psItem.setInt(2, r.getMenuItemId());
                    psItem.setInt(3, r.getQty());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            try (PreparedStatement psPay = con.prepareStatement(insertPayment)) {
                psPay.setInt(1, orderId);
                psPay.setDouble(2, total);
                psPay.setString(3, method);
                psPay.executeUpdate();
            }

            con.commit();
            return orderId;

        } catch (Exception e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ignored) {}
            }
            throw new RuntimeException("Failed to create cafe order: " + e.getMessage(), e);

        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}
