package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.EmployeeDAO;
import com.example.finalbaytjabraproject1111.dao.LookupDAO;
import com.example.finalbaytjabraproject1111.model.Employee;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.AppActions;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.*;

public class EmployeeController {

    @FXML private TableView<Employee> table;
    @FXML private TableColumn<Employee, Integer> idCol;
    @FXML private TableColumn<Employee, String> nameCol;
    @FXML private TableColumn<Employee, String> roleCol;
    @FXML private TableColumn<Employee, Double> salaryCol;
    @FXML private TableColumn<Employee, LocalDate> hireDateCol;
    @FXML private TableColumn<Employee, Boolean> activeCol;

    @FXML private TextField searchField;

    @FXML private TextField nameField;
    @FXML private ComboBox<String> roleBox;
    @FXML private TextField salaryField;
    @FXML private DatePicker hireDatePicker;
    @FXML private CheckBox activeBox;

    private final Map<String, Integer> roleNameToId = new HashMap<>();

    private final ObservableList<Employee> master = FXCollections.observableArrayList();
    private FilteredList<Employee> filtered;

    @FXML
    public void initialize() {

        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getName()));
        roleCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getRoleName()));
        salaryCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getSalary()));
        hireDateCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getHireDate()));
        activeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleBooleanProperty(c.getValue().isActive()).asObject());

        activeBox.setSelected(true);

        loadRoles();
        refreshTable();

        filtered = new FilteredList<>(master, x -> true);
        table.setItems(filtered);

        searchField.textProperty().addListener((obs, o, n) -> applyFilter(n));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldV, e) -> {
            if (e != null) fillForm(e);
        });
    }

    private void loadRoles() {
        roleNameToId.clear();
        Map<Integer, String> map = LookupDAO.getRoles();

        List<String> names = new ArrayList<>();
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            roleNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        roleBox.setItems(FXCollections.observableArrayList(names));
        if (!names.isEmpty()) roleBox.setValue(names.get(0));
    }

    public void refreshTable() {
        master.setAll(EmployeeDAO.getAll());
        applyFilter(searchField.getText());
    }

    private void applyFilter(String text) {
        String q = (text == null) ? "" : text.trim().toLowerCase();
        if (filtered == null) return;

        filtered.setPredicate(e -> {
            if (q.isEmpty()) return true;
            String name = safe(e.getName()).toLowerCase();
            String role = safe(e.getRoleName()).toLowerCase();
            return name.contains(q) || role.contains(q);
        });
    }

    private void fillForm(Employee e) {
        nameField.setText(safe(e.getName()));
        salaryField.setText(e.getSalary() == null ? "" : String.valueOf(e.getSalary()));
        hireDatePicker.setValue(e.getHireDate());
        activeBox.setSelected(e.isActive());

        if (e.getRoleName() != null && roleNameToId.containsKey(e.getRoleName())) {
            roleBox.setValue(e.getRoleName());
        }
    }

    public void addEmployee() {
        if (!validateInputs()) return;

        int roleId = roleNameToId.get(roleBox.getValue());
        Double salary = parseNullableSalaryOrNull(salaryField.getText());
        LocalDate hd = hireDatePicker.getValue();

        try {
            EmployeeDAO.add(new Employee(
                    nameField.getText().trim(),
                    roleId,
                    salary,
                    hd,
                    activeBox.isSelected()
            ));
            refreshTable();
            clearForm();
            AlertUtil.info("Success", "Employee added successfully.");
        } catch (Exception ex) {
            showRootError(ex);
        }
    }

    public void updateEmployee() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.error("Selection", "Select an employee first."); return; }
        if (!validateInputs()) return;
        if (!AlertUtil.confirm("Update this employee?")) return;

        int roleId = roleNameToId.get(roleBox.getValue());
        Double salary = parseNullableSalaryOrNull(salaryField.getText());
        LocalDate hd = hireDatePicker.getValue();

        try {
            EmployeeDAO.update(new Employee(
                    selected.getId(),
                    nameField.getText().trim(),
                    roleId,
                    roleBox.getValue(),
                    salary,
                    hd,
                    activeBox.isSelected()
            ));
            refreshTable();
            clearForm();
            AlertUtil.info("Success", "Employee updated successfully.");
        } catch (Exception ex) {
            showRootError(ex);
        }
    }

    public void deleteEmployee() {
        Employee selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertUtil.error("Selection", "Select an employee first."); return; }
        if (!AlertUtil.confirm("Delete this employee?")) return;

        try {
            EmployeeDAO.delete(selected.getId());
            refreshTable();
            clearForm();
            AlertUtil.info("Success", "Employee deleted successfully.");
        } catch (Exception ex) {
            showRootError(ex);
        }
    }

    public void clearForm() {
        table.getSelectionModel().clearSelection();
        nameField.clear();
        salaryField.clear();
        hireDatePicker.setValue(null);
        activeBox.setSelected(true);
        if (!roleBox.getItems().isEmpty()) roleBox.setValue(roleBox.getItems().get(0));
    }

    public void goBack() {
        Navigator.backOrDashboard();
    }

    public void handleLogout() {
        if (!AlertUtil.confirm("Logout?")) return;
        try {
            AppActions.logout();
        } catch (Exception e) {
            showRootError(e);
        }
    }

    private boolean validateInputs() {
        String name = safe(nameField.getText());
        if (name.isEmpty()) { AlertUtil.error("Validation", "Name is required."); return false; }

        if (roleBox.getValue() == null || !roleNameToId.containsKey(roleBox.getValue())) {
            AlertUtil.error("Validation", "Select a valid role.");
            return false;
        }

        String s = safe(salaryField.getText());
        if (!s.isEmpty()) {
            Double v = ParseUtil.parseNonNegativeDoubleOrNull(s);
            if (v == null) {
                AlertUtil.error("Validation", "Salary must be a number >= 0 (or leave empty).");
                return false;
            }
        }

        return true;
    }

    private Double parseNullableSalaryOrNull(String s) {
        String t = safe(s);
        if (t.isEmpty()) return null;
        Double v = ParseUtil.parseNonNegativeDoubleOrNull(t);
        return v == null ? null : v;
    }

    private void showRootError(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null) root = root.getCause();
        AlertUtil.error("Error", root.getMessage() == null ? root.toString() : root.getMessage());
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }
}
