package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class ManagerDashboardController {

    @FXML
    public void openCustomers() {
        Navigator.goTo("/customer.fxml", "Customer Management");
    }

    @FXML
    public void openMenuItems() {
        Navigator.goTo("/menu_item.fxml", "Menu Item Management");
    }

    @FXML
    public void openOrders() {
        Navigator.goTo("/cafe_order.fxml", "Create Cafe Order");
    }

    @FXML
    public void openStudy() {
        Navigator.goTo("/study_reservation.fxml", "Study Reservations");
    }


    @FXML
    public void openReports() {
        Navigator.goTo("/reports.fxml", "Reports");
    }


    @FXML
    public void openPrinting() {
        Navigator.goTo("/printing_order.fxml", "Create Printing Order");
    }

    @FXML
    public void openInventory() {
        Navigator.goTo("/inventory.fxml", "Inventory - Main Warehouse");
    }

    @FXML
    public void openSuppliers() {
        Navigator.goTo("/suppliers.fxml", "Suppliers");
    }
    @FXML public void openPurchasing() { Navigator.goTo("/purchasing.fxml", "Purchasing"); }

    @FXML
    public void openEmployees() {
        Navigator.goTo("/employee.fxml", "Employee Management");
    }



    @FXML
    public void handleLogout() {
        logout();
    }

    private void notReady(String moduleName) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Not Ready");
        a.setHeaderText(null);
        a.setContentText(moduleName + " will be implemented next.");
        a.showAndWait();
    }

    private void logout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Confirm Logout");
        alert.setContentText("Are you sure you want to logout?");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Session.clear();
            Navigator.clearHistory();
            Navigator.goTo("/login.fxml", "Login", false);
        }
    }
}
