package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.Session;
import javafx.fxml.FXML;

public class EmployeeDashboardController {

    @FXML
    public void openCustomers() {
        Navigator.goTo("/customer.fxml", "Customer Management");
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
    public void openPrinting() {
        Navigator.goTo("/printing_order.fxml", "Create Printing Order");
    }


    @FXML
    public void handleLogout() {
        Session.clear();
        Navigator.clearHistory();
        Navigator.goTo("/login.fxml", "Login", false);
    }
}
