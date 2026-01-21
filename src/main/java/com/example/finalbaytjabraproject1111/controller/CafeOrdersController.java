package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.OrderDAO;
import com.example.finalbaytjabraproject1111.model.OrderRow;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CafeOrdersController {

    @FXML private TableView<OrderRow> table;
    @FXML private TableColumn<OrderRow, Integer> idCol;
    @FXML private TableColumn<OrderRow, Object> dateCol;
    @FXML private TableColumn<OrderRow, String> customerCol;
    @FXML private TableColumn<OrderRow, String> statusCol;
    @FXML private TableColumn<OrderRow, String> payMethodCol;
    @FXML private TableColumn<OrderRow, String> payStatusCol;
    @FXML private TableColumn<OrderRow, Double> totalCol;

    @FXML private TextField searchField;

    private final ObservableList<OrderRow> all = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getOrderId()).asObject());
        dateCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDateTime()));
        customerCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCustomerName()));
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getOrderStatus()));
        payMethodCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPaymentMethod()));
        payStatusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPaymentStatus()));
        totalCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getTotalAmount()).asObject());

        refresh();
        searchField.textProperty().addListener((obs, o, n) -> applyFilter());
    }

    public void refresh() {
        all.setAll(OrderDAO.getCafeOrders());
        applyFilter();
    }

    private void applyFilter() {
        String q = (searchField.getText() == null) ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            table.setItems(all);
            return;
        }

        ObservableList<OrderRow> filtered = FXCollections.observableArrayList();
        for (OrderRow r : all) {
            String id = String.valueOf(r.getOrderId());
            String cust = (r.getCustomerName() == null) ? "" : r.getCustomerName().toLowerCase();
            if (id.contains(q) || cust.contains(q)) filtered.add(r);
        }
        table.setItems(filtered);
    }

    public void viewItems() {
        OrderRow selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.error("Selection", "Select an order first.");
            return;
        }

        AlertUtil.info("Next",
                "Order #" + selected.getOrderId() + " items screen will be added next.");
    }

    public void goBack() {
        Navigator.backOrDashboard();
    }

    public void handleLogout() {
        if (!AlertUtil.confirm("Logout?")) return;
        AppActions.logout();
    }
}
