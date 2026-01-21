package com.example.finalbaytjabraproject1111.dao;

import com.example.finalbaytjabraproject1111.database.DBConnection;
import com.example.finalbaytjabraproject1111.model.SupplyOrderItemRow;

import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class SupplyOrderDAO {

    public static int createSupplyOrder(int supplierId, int warehouseId, LocalDate orderDate, List<SupplyOrderItemRow> items) {
        return createSupplyOrder(supplierId, warehouseId, orderDate, null, "ISSUED", items);
    }

    public static int createSupplyOrder(int supplierId,
                                        int warehouseId,
                                        LocalDate orderDate,
                                        LocalDate deliveryDate,
                                        String status,
                                        List<SupplyOrderItemRow> items) {

        if (items == null || items.isEmpty()) throw new RuntimeException("Supply cart is empty.");

        String normalizedStatus = (status == null || status.trim().isEmpty())
                ? "ISSUED"
                : status.trim().toUpperCase();

        if (!normalizedStatus.equals("ISSUED")
                && !normalizedStatus.equals("DELIVERED")
                && !normalizedStatus.equals("CANCELLED")) {
            normalizedStatus = "ISSUED";
        }

        String insertOrder = """
            INSERT INTO SupplyOrder (SupplierID, WarehouseID, OrderDate, DeliveryDate, SupplyStatusID)
            VALUES (?, ?, ?, ?, (SELECT SupplyStatusID FROM SupplyOrderStatus WHERE SupplyStatusName=?))
        """;

        String insertItem = """
            INSERT INTO SupplyOrderItem (SupplyOrderID, MenuItemID, Quantity, UnitCost)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            int supplyOrderId;

            try (PreparedStatement ps = con.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {

                LocalDate od = (orderDate == null ? LocalDate.now() : orderDate);

                ps.setInt(1, supplierId);
                ps.setInt(2, warehouseId);
                ps.setDate(3, Date.valueOf(od));

                if (deliveryDate == null) ps.setNull(4, Types.DATE);
                else ps.setDate(4, Date.valueOf(deliveryDate));

                ps.setString(5, normalizedStatus);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new RuntimeException("Failed to create supply order (no ID).");
                    supplyOrderId = keys.getInt(1);
                }
            }

            try (PreparedStatement psIt = con.prepareStatement(insertItem)) {
                for (SupplyOrderItemRow r : items) {
                    if (r.getQty() <= 0) throw new RuntimeException("Invalid qty for item: " + r.getItemName());
                    if (r.getUnitCost() < 0) throw new RuntimeException("Invalid unit cost for item: " + r.getItemName());

                    psIt.setInt(1, supplyOrderId);
                    psIt.setInt(2, r.getMenuItemId());
                    psIt.setInt(3, r.getQty());
                    psIt.setDouble(4, r.getUnitCost());
                    psIt.addBatch();
                }
                psIt.executeBatch();
            }

            con.commit();

            if ("DELIVERED".equalsIgnoreCase(normalizedStatus)) {
                if (deliveryDate != null) {
                    setDeliveredWithDate(supplyOrderId, deliveryDate);
                }
                markDelivered(supplyOrderId);
            }

            return supplyOrderId;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create supply order: " + e.getMessage(), e);
        }
    }

    private static void setDeliveredWithDate(int supplyOrderId, LocalDate deliveryDate) {
        String setDeliveredWithGivenDate = """
            UPDATE SupplyOrder
            SET SupplyStatusID = (SELECT SupplyStatusID FROM SupplyOrderStatus WHERE SupplyStatusName='DELIVERED'),
                DeliveryDate = ?
            WHERE SupplyOrderID = ?
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(setDeliveredWithGivenDate)) {

            ps.setDate(1, Date.valueOf(deliveryDate));
            ps.setInt(2, supplyOrderId);
            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Failed to set delivered date: " + e.getMessage(), e);
        }
    }

    public static void markDelivered(int supplyOrderId) {

        String setDelivered = """
            UPDATE SupplyOrder
            SET SupplyStatusID = (SELECT SupplyStatusID FROM SupplyOrderStatus WHERE SupplyStatusName='DELIVERED'),
                DeliveryDate = CURDATE()
            WHERE SupplyOrderID = ?
        """;

        String getWarehouse = "SELECT WarehouseID FROM SupplyOrder WHERE SupplyOrderID=?";
        String getItems = "SELECT MenuItemID, Quantity FROM SupplyOrderItem WHERE SupplyOrderID=?";

        String upsertInventory = """
            INSERT INTO Inventory (WarehouseID, MenuItemID, Quantity)
            VALUES (?, ?, ?)
            ON DUPLICATE KEY UPDATE Quantity = Quantity + VALUES(Quantity)
        """;

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);

            int warehouseId;
            try (PreparedStatement ps = con.prepareStatement(getWarehouse)) {
                ps.setInt(1, supplyOrderId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) throw new RuntimeException("SupplyOrder not found: " + supplyOrderId);
                    warehouseId = rs.getInt(1);
                }
            }

            try (PreparedStatement ps = con.prepareStatement(setDelivered)) {
                ps.setInt(1, supplyOrderId);
                ps.executeUpdate();
            }

            try (PreparedStatement psItems = con.prepareStatement(getItems);
                 PreparedStatement psInv = con.prepareStatement(upsertInventory)) {

                psItems.setInt(1, supplyOrderId);
                try (ResultSet rs = psItems.executeQuery()) {
                    while (rs.next()) {
                        int itemId = rs.getInt("MenuItemID");
                        int qty = rs.getInt("Quantity");

                        psInv.setInt(1, warehouseId);
                        psInv.setInt(2, itemId);
                        psInv.setInt(3, qty);
                        psInv.addBatch();
                    }
                }
                psInv.executeBatch();
            }

            con.commit();

        } catch (Exception e) {
            throw new RuntimeException("Failed to mark delivered: " + e.getMessage(), e);
        }
    }
}
