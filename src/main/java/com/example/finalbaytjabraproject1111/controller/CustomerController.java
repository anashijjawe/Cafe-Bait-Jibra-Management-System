package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.CustomerDAO;
import com.example.finalbaytjabraproject1111.model.Customer;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class CustomerController {

    @FXML private TableView<Customer> table;
    @FXML private TableColumn<Customer, Integer> idCol;
    @FXML private TableColumn<Customer, String> nameCol;
    @FXML private TableColumn<Customer, String> emailCol;
    @FXML private TableColumn<Customer, String> phoneCol;
    @FXML private TableColumn<Customer, LocalDate> joinDateCol;
    @FXML private TableColumn<Customer, Integer> pointsCol;

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private DatePicker joinDatePicker;
    @FXML private TextField pointsField;

    @FXML
    public void initialize() {

        idCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());

        nameCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));

        emailCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));

        phoneCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getPhone()));

        joinDateCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getJoinDate()));

        pointsCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getLoyaltyPoints()).asObject());

        refreshTable();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                nameField.setText(nullSafe(newVal.getName()));
                emailField.setText(nullSafe(newVal.getEmail()));
                phoneField.setText(nullSafe(newVal.getPhone()));
                pointsField.setText(String.valueOf(newVal.getLoyaltyPoints()));
                joinDatePicker.setValue(newVal.getJoinDate());
            }
        });
    }

    public void handleBack() {
        Navigator.backOrDashboard();
    }

    public void handleLogout() {
        if (!AlertUtil.confirm("Logout?")) return;
        AppActions.logout();
    }

    public void addCustomer() {
        if (!validateInputs()) return;

        Integer points = ParseUtil.parsePositiveIntOrNull(pointsField.getText());
        if (points == null) points = 0;

        try {
            CustomerDAO.addCustomer(new Customer(
                    safe(nameField.getText()),
                    safe(emailField.getText()),
                    safe(phoneField.getText()),
                    points,
                    getJoinDateOrToday()
            ));

            refreshTable();
            clearFields();
            AlertUtil.info("Success", "Customer added successfully");

        } catch (RuntimeException ex) {
            AlertUtil.error("Database Error", ex.getMessage());
        }
    }

    public void updateCustomer() {

        Customer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.error("Selection Error", "Please select a customer first");
            return;
        }

        if (!validateInputs()) return;

        if (!AlertUtil.confirm("Are you sure you want to update this customer?")) return;

        Integer points = ParseUtil.parsePositiveIntOrNull(pointsField.getText());
        if (points == null) points = 0;

        try {
            CustomerDAO.updateCustomer(new Customer(
                    selected.getId(),
                    safe(nameField.getText()),
                    safe(emailField.getText()),
                    safe(phoneField.getText()),
                    points,
                    getJoinDateOrToday()
            ));

            refreshTable();
            clearFields();
            AlertUtil.info("Success", "Customer updated successfully");

        } catch (RuntimeException ex) {
            AlertUtil.error("Database Error", ex.getMessage());
        }
    }

    public void deleteCustomer() {

        Customer selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.error("Selection Error", "Please select a customer first");
            return;
        }

        if (!AlertUtil.confirm("Are you sure you want to delete this customer?")) return;

        try {
            CustomerDAO.deleteCustomer(selected.getId());
            refreshTable();
            clearFields();
            AlertUtil.info("Success", "Customer deleted successfully");

        } catch (RuntimeException ex) {
            AlertUtil.error("Database Error", ex.getMessage());
        }
    }

    public void clearForm() {
        table.getSelectionModel().clearSelection();
        clearFields();
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(
                CustomerDAO.getAllCustomers()
        ));
    }

    private void clearFields() {
        nameField.clear();
        emailField.clear();
        phoneField.clear();
        pointsField.clear();
        joinDatePicker.setValue(null);
    }

    private LocalDate getJoinDateOrToday() {
        return (joinDatePicker.getValue() != null) ? joinDatePicker.getValue() : LocalDate.now();
    }

    private boolean validateInputs() {

        String name = safe(nameField.getText());
        String email = safe(emailField.getText());
        String phone = safe(phoneField.getText());
        String pointsStr = safe(pointsField.getText());

        if (name.isEmpty()) {
            AlertUtil.error("Validation Error", "Name is required");
            return false;
        }

        if (email.isEmpty() || !email.contains("@") || !email.contains(".")) {
            AlertUtil.error("Validation Error", "Invalid email address");
            return false;
        }

        if (phone.isEmpty()) {
            AlertUtil.error("Validation Error", "Phone number is required");
            return false;
        }

        if (!pointsStr.isEmpty()) {
            Integer points = ParseUtil.parsePositiveIntOrNull(pointsStr);
            if (points == null) {
                try {
                    int v = Integer.parseInt(pointsStr.trim());
                    if (v < 0) {
                        AlertUtil.error("Validation Error", "Points must be zero or more");
                        return false;
                    }
                } catch (Exception e) {
                    AlertUtil.error("Validation Error", "Points must be a number");
                    return false;
                }
            }
        }

        return true;
    }

    private String nullSafe(String s) {
        return s == null ? "" : s;
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
