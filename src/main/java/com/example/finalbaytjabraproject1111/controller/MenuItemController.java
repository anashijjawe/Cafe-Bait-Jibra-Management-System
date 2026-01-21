package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.LookupDAO;
import com.example.finalbaytjabraproject1111.dao.MenuItemDAO;
import com.example.finalbaytjabraproject1111.model.MenuItem;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.*;

public class MenuItemController {

    @FXML private TableView<MenuItem> table;
    @FXML private TableColumn<MenuItem, Integer> idCol;
    @FXML private TableColumn<MenuItem, String> nameCol;
    @FXML private TableColumn<MenuItem, String> categoryCol;
    @FXML private TableColumn<MenuItem, Double> priceCol;
    @FXML private TableColumn<MenuItem, Boolean> availCol;

    @FXML private TextField nameField;
    @FXML private ComboBox<String> categoryBox;
    @FXML private TextField priceField;
    @FXML private CheckBox availableBox;

    private final Map<String, Integer> categoryNameToId = new HashMap<>();

    @FXML
    public void initialize() {

        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        categoryCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCategoryName()));
        priceCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPrice()).asObject());
        availCol.setCellValueFactory(c -> new javafx.beans.property.SimpleBooleanProperty(c.getValue().isAvailable()).asObject());

        availableBox.setSelected(true);

        loadCategories();
        refreshTable();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, m) -> {
            if (m != null) {
                nameField.setText(safe(m.getName()));
                priceField.setText(String.valueOf(m.getPrice()));
                availableBox.setSelected(m.isAvailable());

                if (m.getCategoryName() != null) categoryBox.setValue(m.getCategoryName());
            }
        });
    }

    private void loadCategories() {
        categoryNameToId.clear();
        Map<Integer, String> map = LookupDAO.getMenuCategories();

        List<String> names = new ArrayList<>();
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            categoryNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        categoryBox.setItems(FXCollections.observableArrayList(names));
        if (!names.isEmpty()) categoryBox.setValue(names.get(0));
    }

    public void addItem() {
        if (!validate()) return;

        try {
            int catId = categoryNameToId.get(categoryBox.getValue());

            Double priceObj = ParseUtil.parseNonNegativeDoubleOrNull(priceField.getText());
            if (priceObj == null) {
                AlertUtil.error("Validation", "Price must be a number >= 0.");
                return;
            }

            MenuItemDAO.add(new MenuItem(
                    safe(nameField.getText()),
                    catId,
                    priceObj,
                    availableBox.isSelected()
            ));

            refreshTable();
            clearForm();
            AlertUtil.info("Success", "Menu item added successfully.");

        } catch (RuntimeException ex) {
            AlertUtil.error("Database Error", ex.getMessage());
        }
    }

    public void updateItem() {
        MenuItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.error("Selection", "Select an item first."); return; }
        if (!validate()) return;
        if (!AlertUtil.confirm("Update this item?")) return;

        int catId = categoryNameToId.get(categoryBox.getValue());

        Double priceObj = ParseUtil.parseNonNegativeDoubleOrNull(priceField.getText());
        if (priceObj == null) {
            AlertUtil.error("Validation", "Price must be a number >= 0.");
            return;
        }

        MenuItemDAO.update(new MenuItem(
                selected.getId(),
                safe(nameField.getText()),
                catId,
                priceObj,
                availableBox.isSelected()
        ));

        refreshTable();
        clearForm();
        AlertUtil.info("Success", "Menu item updated successfully.");
    }

    public void deleteItem() {
        MenuItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.error("Selection", "Select an item first."); return; }
        if (!AlertUtil.confirm("Delete this item?")) return;

        MenuItemDAO.delete(selected.getId());
        refreshTable();
        clearForm();
        AlertUtil.info("Success", "Menu item deleted successfully.");
    }

    public void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        priceField.clear();
        availableBox.setSelected(true);
        if (!categoryBox.getItems().isEmpty()) categoryBox.setValue(categoryBox.getItems().get(0));
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(MenuItemDAO.getAll()));
    }

    public void handleBack() {
        Navigator.backOrDashboard();
    }

    public void handleLogout() {
        if (!AlertUtil.confirm("Logout?")) return;
        AppActions.logout();
    }

    private boolean validate() {
        String name = safe(nameField.getText());

        if (name.isEmpty()) { AlertUtil.error("Validation", "Name is required."); return false; }
        if (categoryBox.getValue() == null || !categoryNameToId.containsKey(categoryBox.getValue())) {
            AlertUtil.error("Validation", "Select a valid category.");
            return false;
        }

        Double p = ParseUtil.parseNonNegativeDoubleOrNull(priceField.getText());
        if (p == null) {
            AlertUtil.error("Validation", "Price must be a number >= 0.");
            return false;
        }

        return true;
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }
}
