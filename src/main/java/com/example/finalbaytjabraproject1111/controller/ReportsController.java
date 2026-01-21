package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.ReportsDAO;
import com.example.finalbaytjabraproject1111.model.ReportServiceRow;
import com.example.finalbaytjabraproject1111.model.TopCustomerRow;
import com.example.finalbaytjabraproject1111.model.TopItemRow;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class ReportsController {

    @FXML private TableView<ReportServiceRow> serviceTable;
    @FXML private TableColumn<ReportServiceRow, String> serviceCol;
    @FXML private TableColumn<ReportServiceRow, Double> revenueCol;

    @FXML private TableView<TopCustomerRow> customerTable;
    @FXML private TableColumn<TopCustomerRow, String> customerNameCol;
    @FXML private TableColumn<TopCustomerRow, Double> customerTotalCol;

    @FXML private TableView<TopItemRow> itemTable;
    @FXML private TableColumn<TopItemRow, String> itemNameCol;
    @FXML private TableColumn<TopItemRow, Integer> itemQtyCol;

    @FXML
    public void initialize() {

        serviceCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getServiceName()));
        revenueCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getRevenue()).asObject());

        customerNameCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getCustomerName()));
        customerTotalCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getTotalSpent()).asObject());

        itemNameCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getItemName()));
        itemQtyCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getQty()).asObject());

        refreshAll();
    }

    public void refreshAll() {
        try {
            serviceTable.setItems(FXCollections.observableArrayList(
                    ReportsDAO.getRevenueByService()));

            customerTable.setItems(FXCollections.observableArrayList(
                    ReportsDAO.getTopCustomers()));

            itemTable.setItems(FXCollections.observableArrayList(
                    ReportsDAO.getTopItems()));

        } catch (Exception ex) {
            AlertUtil.error("Report Error", rootMsg(ex));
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
        return r.getMessage() == null ? r.toString() : r.getMessage();
    }
}
