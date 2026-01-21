package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.CustomerDAO;
import com.example.finalbaytjabraproject1111.dao.MenuItemDAO;
import com.example.finalbaytjabraproject1111.dao.OrderDAO;
import com.example.finalbaytjabraproject1111.model.CartRow;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CafeOrderController {

    @FXML private ComboBox<String> customerBox;
    @FXML private ComboBox<String> menuItemBox;
    @FXML private TextField qtyField;

    @FXML private TableView<CartRow> cartTable;
    @FXML private TableColumn<CartRow, String> cartItemCol;
    @FXML private TableColumn<CartRow, Double> cartPriceCol;
    @FXML private TableColumn<CartRow, Integer> cartQtyCol;
    @FXML private TableColumn<CartRow, Double> cartSubCol;

    @FXML private Label totalLabel;
    @FXML private ComboBox<String> paymentMethodBox;

    private final ObservableList<CartRow> cart = FXCollections.observableArrayList();

    private final Map<String, Integer> customerLabelToId = new HashMap<>();
    private final Map<String, Integer> itemLabelToId = new HashMap<>();
    private final Map<Integer, Double> itemIdToPrice = new HashMap<>();
    private final Map<Integer, String> itemIdToName = new HashMap<>();

    @FXML
    public void initialize() {

        cartItemCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getItemName()));

        cartPriceCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()).asObject());

        cartQtyCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getQty()).asObject());

        cartSubCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getSubtotal()).asObject());

        cartTable.setItems(cart);

        paymentMethodBox.setItems(FXCollections.observableArrayList("CASH", "CARD"));
        paymentMethodBox.setValue("CASH");

        refreshCustomers();
        refreshMenuItems();

        qtyField.setText("1");
        updateTotal();
    }

    public void refreshCustomers() {
        customerLabelToId.clear();
        Map<Integer, String> choices = CustomerDAO.getCustomerChoices();

        List<String> labels = new ArrayList<>();
        for (Map.Entry<Integer, String> e : choices.entrySet()) {
            customerLabelToId.put(e.getValue(), e.getKey());
            labels.add(e.getValue());
        }

        customerBox.setItems(FXCollections.observableArrayList(labels));
        if (!labels.isEmpty()) customerBox.setValue(labels.get(0));
    }

    public void refreshMenuItems() {
        itemLabelToId.clear();
        itemIdToPrice.clear();
        itemIdToName.clear();

        Map<Integer, String> choices = MenuItemDAO.getAvailableMenuItemChoices();

        List<String> labels = new ArrayList<>();
        for (Map.Entry<Integer, String> e : choices.entrySet()) {
            int id = e.getKey();
            String label = e.getValue();

            double price = parseLastNumber(label);

            itemLabelToId.put(label, id);
            itemIdToPrice.put(id, price);

            String name = label.split(" - ")[0];
            itemIdToName.put(id, name);

            labels.add(label);
        }

        menuItemBox.setItems(FXCollections.observableArrayList(labels));
        if (!labels.isEmpty()) menuItemBox.setValue(labels.get(0));
    }

    public void addToCart() {

        if (customerBox.getValue() == null) {
            AlertUtil.error("Validation Error", "Please select a customer.");
            return;
        }

        if (menuItemBox.getValue() == null) {
            AlertUtil.error("Validation Error", "Please select a menu item.");
            return;
        }

        int qty;
        try { qty = Integer.parseInt(qtyField.getText().trim()); }
        catch (Exception e) { qty = -1; }
        if (qty <= 0) {
            AlertUtil.error("Validation Error", "Quantity must be a positive number.");
            return;
        }

        Integer itemIdObj = itemLabelToId.get(menuItemBox.getValue());
        if (itemIdObj == null) {
            AlertUtil.error("Validation Error", "Invalid menu item. Refresh and try again.");
            return;
        }

        int itemId = itemIdObj;
        double price = itemIdToPrice.getOrDefault(itemId, 0.0);
        String name = itemIdToName.getOrDefault(itemId, "Item");

        for (CartRow row : cart) {
            if (row.getMenuItemId() == itemId) {
                row.setQty(row.getQty() + qty);
                cartTable.refresh();
                updateTotal();
                qtyField.setText("1");
                return;
            }
        }

        cart.add(new CartRow(itemId, name, price, qty));
        updateTotal();
        qtyField.setText("1");
    }

    public void removeSelected() {
        CartRow selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cart.remove(selected);
            updateTotal();
        }
    }

    public void clearCart() {
        cart.clear();
        updateTotal();
    }

    public void createOrder() {

        String customerLabel = customerBox.getValue();
        if (customerLabel == null || customerLabel.trim().isEmpty()) {
            AlertUtil.error("Validation Error", "Please select a customer.");
            return;
        }

        Integer customerIdObj = customerLabelToId.get(customerLabel);
        if (customerIdObj == null) {
            AlertUtil.error("Validation Error", "Selected customer is not valid. Click Refresh and try again.");
            return;
        }
        int customerId = customerIdObj;

        if (cart.isEmpty()) {
            AlertUtil.error("Validation Error", "Cart is empty.");
            return;
        }

        for (CartRow r : cart) {
            if (r == null || r.getMenuItemId() <= 0 || r.getQty() <= 0) {
                AlertUtil.error("Validation Error", "Cart has invalid item/quantity.");
                return;
            }
        }

        String method = paymentMethodBox.getValue();
        if (method == null || method.trim().isEmpty()) method = "CASH";

        method = method.trim().toUpperCase();
        if (!method.equals("CASH") && !method.equals("CARD")) {
            AlertUtil.error("Validation Error", "Payment method must be CASH or CARD.");
            return;
        }

        double total = 0;
        for (CartRow r : cart) total += r.getSubtotal();

        if (!AlertUtil.confirm("Create order and mark as PAID?\nTotal = " + String.format("%.2f", total))) return;

        try {
            Integer employeeId = null;
            int orderId = OrderDAO.createCafeOrder(customerId, employeeId, new ArrayList<>(cart), method);

            AlertUtil.info("Success",
                    "Order created successfully.\nOrder ID = " + orderId +
                            "\nTotal = " + String.format("%.2f", total) +
                            "\nPayment = " + method + " (PAID)");

            clearCart();

        } catch (Exception ex) {
            AlertUtil.error("Database Error", rootMsg(ex));
        }
    }

    private void updateTotal() {
        double total = 0;
        for (CartRow r : cart) total += r.getSubtotal();
        totalLabel.setText(String.format("%.2f", total));
    }

    private double parseLastNumber(String label) {
        try {
            String[] parts = label.split(" - ");
            return ParseUtil.safeDouble(parts[parts.length - 1].trim(), 0.0);
        } catch (Exception e) {
            return 0.0;
        }
    }

    public void goBack() {
        Navigator.backOrDashboard();
    }

    public void handleLogout() {
        if (!AlertUtil.confirm("Logout?")) return;
        AppActions.logout();
    }

    private String rootMsg(Throwable ex) {
        Throwable r = ex;
        while (r.getCause() != null) r = r.getCause();
        return (r.getMessage() == null) ? r.toString() : r.getMessage();
    }
}
