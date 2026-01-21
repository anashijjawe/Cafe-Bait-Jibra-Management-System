package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.InventoryDAO;
import com.example.finalbaytjabraproject1111.dao.LookupDAO;
import com.example.finalbaytjabraproject1111.model.InventoryRow;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.*;

public class InventoryController {

    @FXML private TableView<InventoryRow> table;
    @FXML private TableColumn<InventoryRow, Integer> itemIdCol;
    @FXML private TableColumn<InventoryRow, String> itemNameCol;
    @FXML private TableColumn<InventoryRow, String> categoryCol;
    @FXML private TableColumn<InventoryRow, Double> priceCol;
    @FXML private TableColumn<InventoryRow, Boolean> availableCol;
    @FXML private TableColumn<InventoryRow, Integer> qtyCol;
    @FXML private TableColumn<InventoryRow, String> updatedCol;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterBox;
    @FXML private CheckBox onlyAvailableBox;

    @FXML private Label selectedLabel;
    @FXML private TextField newQtyField;
    @FXML private TextField deltaField;

    private final Map<String, Integer> categoryNameToId = new LinkedHashMap<>();

    @FXML
    public void initialize() {

        itemIdCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getMenuItemId()).asObject());
        itemNameCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getItemName()));
        categoryCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getCategoryName()));
        priceCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()).asObject());
        availableCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleBooleanProperty(c.getValue().isAvailable()).asObject());
        qtyCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getQuantity()).asObject());

        updatedCol.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty("-"));

        loadCategoryFilter();
        refresh();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, row) -> {
            if (row == null) {
                selectedLabel.setText("(none)");
            } else {
                selectedLabel.setText(row.getItemName() + " (ID=" + row.getMenuItemId() + ")");
                newQtyField.setText(String.valueOf(row.getQuantity()));
                deltaField.clear();
            }
        });

        searchField.textProperty().addListener((o,a,b)-> refresh());
        onlyAvailableBox.selectedProperty().addListener((o,a,b)-> refresh());
        categoryFilterBox.valueProperty().addListener((o,a,b)-> refresh());
    }

    private void loadCategoryFilter() {
        categoryNameToId.clear();
        Map<Integer, String> map = LookupDAO.getMenuCategories();

        List<String> names = new ArrayList<>();
        names.add("All");
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            categoryNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        categoryFilterBox.setItems(FXCollections.observableArrayList(names));
        categoryFilterBox.setValue("All");
    }

    public void refresh() {
        String search = searchField.getText();
        boolean onlyAvail = onlyAvailableBox.isSelected();

        Integer catId = null;
        String catName = categoryFilterBox.getValue();
        if (catName != null && !catName.equals("All")) {
            catId = categoryNameToId.get(catName);
        }

        table.setItems(FXCollections.observableArrayList(
                InventoryDAO.loadMainWarehouseInventory(search, catId, onlyAvail)
        ));
    }

    public void setQuantity() {
        InventoryRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) { AlertUtil.error("Selection", "Select an item first."); return; }

        int qty = ParseUtil.safeInt(newQtyField.getText(), Integer.MIN_VALUE);
        if (qty == Integer.MIN_VALUE) {
            AlertUtil.error("Validation", "New Quantity must be a number.");
            return;
        }
        if (qty < 0) { AlertUtil.error("Validation", "Quantity cannot be negative."); return; }

        try {
            InventoryDAO.setQuantityMainWarehouse(row.getMenuItemId(), qty);
            AlertUtil.info("Success", "Quantity updated.");
            refresh();
        } catch (Exception ex) {
            AlertUtil.error("DB Error", rootMsg(ex));
        }
    }

    public void adjustQuantity() {
        InventoryRow row = table.getSelectionModel().getSelectedItem();
        if (row == null) { AlertUtil.error("Selection", "Select an item first."); return; }

        int delta = ParseUtil.safeInt(deltaField.getText(), Integer.MIN_VALUE);
        if (delta == Integer.MIN_VALUE) {
            AlertUtil.error("Validation", "Adjust value must be a number (e.g. 10 or -5).");
            return;
        }

        try {
            InventoryDAO.adjustQuantityMainWarehouse(row.getMenuItemId(), delta);
            AlertUtil.info("Success", "Quantity adjusted.");
            refresh();
        } catch (Exception ex) {
            AlertUtil.error("DB Error", rootMsg(ex));
        }
    }

    public void goBack() {
        Navigator.backOrDashboard();
    }

    private String rootMsg(Throwable ex) {
        Throwable r = ex;
        while (r.getCause() != null) r = r.getCause();
        return (r.getMessage() == null) ? r.toString() : r.getMessage();
    }
}
