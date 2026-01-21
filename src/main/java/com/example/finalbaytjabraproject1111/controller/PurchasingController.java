package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.LookupDAO;
import com.example.finalbaytjabraproject1111.dao.MenuItemDAO;
import com.example.finalbaytjabraproject1111.dao.SupplierDAO;
import com.example.finalbaytjabraproject1111.dao.SupplyOrderDAO;
import com.example.finalbaytjabraproject1111.dao.WarehouseDAO;
import com.example.finalbaytjabraproject1111.model.SupplyOrderItemRow;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.*;

public class PurchasingController {

    @FXML private ComboBox<String> supplierBox;
    @FXML private ComboBox<String> warehouseBox;
    @FXML private ComboBox<String> statusBox;

    @FXML private DatePicker orderDatePicker;
    @FXML private DatePicker deliveryDatePicker;

    @FXML private ComboBox<String> menuItemBox;
    @FXML private TextField qtyField;
    @FXML private TextField unitCostField;

    @FXML private TableView<SupplyOrderItemRow> itemsTable;
    @FXML private TableColumn<SupplyOrderItemRow, String> itemNameCol;
    @FXML private TableColumn<SupplyOrderItemRow, Integer> qtyCol;
    @FXML private TableColumn<SupplyOrderItemRow, Double> unitCostCol;
    @FXML private TableColumn<SupplyOrderItemRow, Double> subTotalCol;

    @FXML private Label totalLabel;

    private final ObservableList<SupplyOrderItemRow> items = FXCollections.observableArrayList();

    private final Map<String, Integer> supplierLabelToId = new HashMap<>();
    private final Map<String, Integer> warehouseNameToId = new HashMap<>();
    private final Map<String, Integer> menuLabelToId = new HashMap<>();
    private final Map<Integer, String> menuIdToName = new HashMap<>();

    @FXML
    public void initialize() {

        itemNameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getItemName()));
        qtyCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getQty()).asObject());
        unitCostCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getUnitCost()).asObject());
        subTotalCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getSubtotal()).asObject());

        itemsTable.setItems(items);

        orderDatePicker.setValue(LocalDate.now());
        deliveryDatePicker.setValue(null);

        statusBox.setItems(FXCollections.observableArrayList(LookupDAO.getSupplyStatusNames()));
        statusBox.setValue("ISSUED");

        refreshSuppliers();
        refreshWarehouses();
        refreshMenuItems();

        qtyField.setText("1");
        unitCostField.setText("1.00");
        updateTotal();
    }

    private void refreshSuppliers() {
        supplierLabelToId.clear();
        Map<Integer, String> map = SupplierDAO.getSupplierChoices();

        List<String> labels = new ArrayList<>();
        for (var e : map.entrySet()) {
            supplierLabelToId.put(e.getValue(), e.getKey());
            labels.add(e.getValue());
        }

        supplierBox.setItems(FXCollections.observableArrayList(labels));
        if (!labels.isEmpty()) supplierBox.setValue(labels.get(0));
    }

    private void refreshWarehouses() {
        warehouseNameToId.clear();
        Map<Integer, String> map = WarehouseDAO.getAllWarehouses();

        List<String> names = new ArrayList<>();
        for (var e : map.entrySet()) {
            warehouseNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        warehouseBox.setItems(FXCollections.observableArrayList(names));

        if (warehouseNameToId.containsKey("Main Warehouse")) warehouseBox.setValue("Main Warehouse");
        else if (!names.isEmpty()) warehouseBox.setValue(names.get(0));
    }

    private void refreshMenuItems() {
        menuLabelToId.clear();
        menuIdToName.clear();

        Map<Integer, String> map = MenuItemDAO.getAvailableMenuItemChoices();
        List<String> labels = new ArrayList<>();

        for (var e : map.entrySet()) {
            menuLabelToId.put(e.getValue(), e.getKey());

            String name = e.getValue().split(" - ")[0];
            menuIdToName.put(e.getKey(), name);

            labels.add(e.getValue());
        }

        menuItemBox.setItems(FXCollections.observableArrayList(labels));
        if (!labels.isEmpty()) menuItemBox.setValue(labels.get(0));
    }

    public void addItemToOrder() {

        String menuLabel = menuItemBox.getValue();
        if (menuLabel == null) {
            AlertUtil.error("Validation", "Select a menu item.");
            return;
        }

        Integer menuId = menuLabelToId.get(menuLabel);
        if (menuId == null) {
            AlertUtil.error("Validation", "Invalid menu item. Refresh and try again.");
            return;
        }

        Integer qtyObj = ParseUtil.parsePositiveIntOrNull(qtyField.getText());
        if (qtyObj == null) {
            AlertUtil.error("Validation", "Qty must be > 0.");
            return;
        }
        int qty = qtyObj;

        Double unitObj = ParseUtil.parseNonNegativeDoubleOrNull(unitCostField.getText());
        if (unitObj == null) {
            AlertUtil.error("Validation", "Unit cost must be >= 0.");
            return;
        }
        double unit = unitObj;

        for (SupplyOrderItemRow r : items) {
            if (r.getMenuItemId() == menuId) {
                r.setQty(r.getQty() + qty);
                r.setUnitCost(unit);
                itemsTable.refresh();
                updateTotal();
                qtyField.setText("1");
                return;
            }
        }

        items.add(new SupplyOrderItemRow(menuId, menuIdToName.get(menuId), qty, unit));
        updateTotal();
        qtyField.setText("1");
    }

    public void removeSelected() {
        SupplyOrderItemRow sel = itemsTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            items.remove(sel);
            updateTotal();
        }
    }

    public void clearItems() {
        items.clear();
        updateTotal();
    }

    public void createSupplyOrder() {

        String sLabel = supplierBox.getValue();
        if (sLabel == null || sLabel.trim().isEmpty()) {
            AlertUtil.error("Validation", "Select supplier.");
            return;
        }
        Integer supplierId = supplierLabelToId.get(sLabel);
        if (supplierId == null) {
            AlertUtil.error("Validation", "Invalid supplier.");
            return;
        }

        String wName = warehouseBox.getValue();
        if (wName == null) {
            AlertUtil.error("Validation", "Select warehouse.");
            return;
        }
        Integer warehouseId = warehouseNameToId.get(wName);
        if (warehouseId == null) {
            AlertUtil.error("Validation", "Invalid warehouse.");
            return;
        }

        String status = statusBox.getValue();
        if (status == null) status = "ISSUED";

        LocalDate orderDate = orderDatePicker.getValue();
        if (orderDate == null) orderDate = LocalDate.now();

        LocalDate deliveryDate = deliveryDatePicker.getValue();

        if (items.isEmpty()) {
            AlertUtil.error("Validation", "No items in order.");
            return;
        }

        updateTotal();
        Double totalObj = ParseUtil.parseNonNegativeDoubleOrNull(totalLabel.getText());
        double total = (totalObj == null) ? 0.0 : totalObj;

        boolean delivered = status.equalsIgnoreCase("DELIVERED");

        String msg = "Create Supply Order?\nItems = " + items.size()
                + "\nTotal = " + String.format("%.2f", total)
                + "\nStatus = " + status
                + (delivered
                ? "\nInventory WILL increase now (DELIVERED)"
                : "\nInventory will NOT change (ISSUED/CANCELLED)");

        if (!AlertUtil.confirm(msg)) return;

        try {
            int supplyOrderId = SupplyOrderDAO.createSupplyOrder(
                    supplierId,
                    warehouseId,
                    orderDate,
                    deliveryDate,
                    status,
                    new ArrayList<>(items)
            );

            AlertUtil.info("Success", "Supply Order created.\nSupplyOrderID = " + supplyOrderId);
            clearForm();

        } catch (Exception ex) {
            Throwable root = ex;
            while (root.getCause() != null) root = root.getCause();
            AlertUtil.error("Database Error", root.getMessage() == null ? root.toString() : root.getMessage());
        }
    }

    public void clearForm() {
        clearItems();
        orderDatePicker.setValue(LocalDate.now());
        deliveryDatePicker.setValue(null);
        statusBox.setValue("ISSUED");
        qtyField.setText("1");
        unitCostField.setText("1.00");
    }

    public void handleBack() {
        Navigator.backOrDashboard();
    }

    public void handleLogout() {
        if (!AlertUtil.confirm("Logout?")) return;
        AppActions.logout();
    }

    private void updateTotal() {
        double t = 0;
        for (SupplyOrderItemRow r : items) t += r.getSubtotal();
        totalLabel.setText(String.format("%.2f", t));
    }
}
