package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.SupplierDAO;
import com.example.finalbaytjabraproject1111.model.Supplier;
import com.example.finalbaytjabraproject1111.util.Navigator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import com.example.finalbaytjabraproject1111.dao.LookupDAO;

import java.util.HashMap;
import java.util.Map;

public class SupplierController {

    @FXML private TextField companyField;
    @FXML private TextField contactField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> typeBox;

    @FXML private TableView<Supplier> table;
    @FXML private TableColumn<Supplier, Integer> idCol;
    @FXML private TableColumn<Supplier, String> companyCol;
    @FXML private TableColumn<Supplier, String> typeCol;
    @FXML private TableColumn<Supplier, String> phoneCol;
    @FXML private TableColumn<Supplier, String> emailCol;

    private final ObservableList<Supplier> data = FXCollections.observableArrayList();
    private final Map<String, Integer> typeNameToId = new HashMap<>();

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("supplierId"));
        companyCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("companyName"));
        typeCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("supplyTypeName"));
        phoneCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("phone"));
        emailCol.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("email"));

        table.setItems(data);

        refreshTypes();
        refreshTable();

        table.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel == null) return;
            companyField.setText(sel.getCompanyName());
            contactField.setText(sel.getContactPerson());
            phoneField.setText(sel.getPhone());
            emailField.setText(sel.getEmail());
            if (sel.getSupplyTypeName() != null) typeBox.setValue(sel.getSupplyTypeName());
        });
    }

    private void refreshTypes() {
        typeNameToId.clear();

        Map<Integer, String> map = LookupDAO.getSupplierTypes();
        ObservableList<String> names = FXCollections.observableArrayList();

        for (var e : map.entrySet()) {
            typeNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        typeBox.setItems(names);
        if (!names.isEmpty() && typeBox.getValue() == null) typeBox.setValue(names.get(0));
    }

    private void refreshTable() {
        data.setAll(SupplierDAO.getAllSuppliers());
    }

    public void addSupplier() {
        String company = trim(companyField.getText());
        if (company.isEmpty()) { error("Validation", "Company name is required."); return; }

        Integer typeId = typeNameToId.get(typeBox.getValue());
        if (typeId == null) { error("Validation", "Select a valid supplier type."); return; }

        Supplier s = new Supplier(
                company,
                trimOrNull(contactField.getText()),
                trimOrNull(phoneField.getText()),
                trimOrNull(emailField.getText()),
                typeId
        );

        try {
            SupplierDAO.add(s);
            info("Success", "Supplier added.");
            clearForm();
            refreshTable();
        } catch (Exception ex) {
            error("Database Error", rootMsg(ex));
        }
    }

    public void updateSupplier() {
        Supplier sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { error("Validation", "Select a supplier to update."); return; }

        String company = trim(companyField.getText());
        if (company.isEmpty()) { error("Validation", "Company name is required."); return; }

        Integer typeId = typeNameToId.get(typeBox.getValue());
        if (typeId == null) { error("Validation", "Select a valid supplier type."); return; }

        sel.setCompanyName(company);
        sel.setContactPerson(trimOrNull(contactField.getText()));
        sel.setPhone(trimOrNull(phoneField.getText()));
        sel.setEmail(trimOrNull(emailField.getText()));
        sel.setSupplyTypeId(typeId);

        try {
            SupplierDAO.update(sel);
            info("Success", "Supplier updated.");
            clearForm();
            refreshTable();
        } catch (Exception ex) {
            error("Database Error", rootMsg(ex));
        }
    }

    public void deleteSupplier() {
        Supplier sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { error("Validation", "Select a supplier to delete."); return; }

        if (!confirm("Delete supplier: " + sel.getCompanyName() + "?")) return;

        try {
            SupplierDAO.delete(sel.getSupplierId());
            info("Success", "Supplier deleted.");
            clearForm();
            refreshTable();
        } catch (Exception ex) {
            error("Database Error", rootMsg(ex));
        }
    }

    public void clearForm() {
        companyField.clear();
        contactField.clear();
        phoneField.clear();
        emailField.clear();
        if (typeBox.getItems() != null && !typeBox.getItems().isEmpty()) typeBox.setValue(typeBox.getItems().get(0));
        table.getSelectionModel().clearSelection();
    }

    public void handleBack() {
        Navigator.backOrDashboard();
    }

    private String trim(String s) { return s == null ? "" : s.trim(); }
    private String trimOrNull(String s) {
        String t = trim(s);
        return t.isEmpty() ? null : t;
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirmation");
        a.setHeaderText(null);
        a.setContentText(msg);
        return a.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void info(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void error(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private String rootMsg(Exception ex) {
        Throwable root = ex;
        while (root.getCause() != null) root = root.getCause();
        return root.getMessage() == null ? root.toString() : root.getMessage();
    }
}
