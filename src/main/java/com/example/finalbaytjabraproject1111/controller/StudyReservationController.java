package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.CustomerDAO;
import com.example.finalbaytjabraproject1111.dao.RoomTypeDAO;
import com.example.finalbaytjabraproject1111.dao.StudyReservationDAO;
import com.example.finalbaytjabraproject1111.model.StudyReservationRow;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class StudyReservationController {

    @FXML private ComboBox<String> customerBox;
    @FXML private ComboBox<String> roomTypeBox;
    @FXML private TextField hoursField;
    @FXML private DatePicker startDatePicker;
    @FXML private TextField startTimeField;
    @FXML private ComboBox<String> paymentMethodBox;
    @FXML private Label totalLabel;

    @FXML private TableView<StudyReservationRow> table;
    @FXML private TableColumn<StudyReservationRow, Integer> orderIdCol;
    @FXML private TableColumn<StudyReservationRow, String> customerCol;
    @FXML private TableColumn<StudyReservationRow, String> roomTypeCol;
    @FXML private TableColumn<StudyReservationRow, Integer> roomIdCol;
    @FXML private TableColumn<StudyReservationRow, String> startCol;
    @FXML private TableColumn<StudyReservationRow, String> endCol;
    @FXML private TableColumn<StudyReservationRow, Double> amountCol;

    private final Map<String, Integer> customerLabelToId = new HashMap<>();
    private final Map<String, Integer> roomTypeLabelToId = new HashMap<>();

    @FXML
    public void initialize() {

        orderIdCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getOrderId()).asObject());
        customerCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getCustomerLabel()));
        roomTypeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getRoomTypeName()));
        roomIdCol.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getRoomId()).asObject());
        startCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStart()));
        endCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEnd()));
        amountCol.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getAmount()).asObject());

        paymentMethodBox.setItems(FXCollections.observableArrayList("CASH", "CARD"));
        paymentMethodBox.setValue("CASH");

        hoursField.setText("1");
        startDatePicker.setValue(LocalDate.now());
        startTimeField.setText("14:00");

        refreshCustomers();
        refreshRoomTypes();
        refreshTable();

        hoursField.textProperty().addListener((o, a, b) -> updateEstimate());
        startDatePicker.valueProperty().addListener((o, a, b) -> updateEstimate());
        startTimeField.textProperty().addListener((o, a, b) -> updateEstimate());
        roomTypeBox.valueProperty().addListener((o, a, b) -> updateEstimate());

        updateEstimate();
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

    private void refreshRoomTypes() {
        roomTypeLabelToId.clear();
        Map<Integer, String> map = RoomTypeDAO.getRoomTypeChoices();

        List<String> labels = new ArrayList<>();
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            roomTypeLabelToId.put(e.getValue(), e.getKey());
            labels.add(e.getValue());
        }
        roomTypeBox.setItems(FXCollections.observableArrayList(labels));
        if (!labels.isEmpty()) roomTypeBox.setValue(labels.get(0));
    }

    public void checkAvailability() {
        ParsedInput in = parseInputs(false);
        if (in == null) return;

        Integer roomId = StudyReservationDAO.findAvailableRoom(in.roomTypeId, in.start, in.end);
        if (roomId == null) {
            AlertUtil.info("Not Available", "No available room for this type/time.\nTry different time or duration.");
        } else {
            AlertUtil.info("Available ✅", "Available RoomID = " + roomId);
        }
    }

    public void createReservation() {
        ParsedInput in = parseInputs(true);
        if (in == null) return;

        Integer roomId = StudyReservationDAO.findAvailableRoom(in.roomTypeId, in.start, in.end);
        if (roomId == null) {
            AlertUtil.error("Not Available", "No available room for this type/time.");
            return;
        }

        if (!AlertUtil.confirm("Create reservation and mark as PAID?\nRoomID = " + roomId +
                "\nTotal = " + String.format("%.2f", in.amount))) return;

        try {
            int orderId = StudyReservationDAO.createStudyReservation(
                    in.customerId, null, roomId, in.start, in.end, in.amount, in.paymentMethod
            );
            AlertUtil.info("Success", "Reservation created.\nOrderID = " + orderId + "\nRoomID = " + roomId);
            refreshTable();
            updateEstimate();

        } catch (Exception ex) {
            Throwable root = ex;
            while (root.getCause() != null) root = root.getCause();
            AlertUtil.error("Database Error", root.getMessage() == null ? root.toString() : root.getMessage());
        }
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(StudyReservationDAO.getRecentReservations()));
    }

    private void updateEstimate() {
        ParsedInput in = parseInputs(false);
        if (in == null) {
            totalLabel.setText("0.00");
            return;
        }
        totalLabel.setText(String.format("%.2f", in.amount));
    }

    private ParsedInput parseInputs(boolean strictValidation) {

        String customerLabel = customerBox.getValue();
        Integer customerIdObj = (customerLabel == null) ? null : customerLabelToId.get(customerLabel);
        if (strictValidation && customerIdObj == null) {
            AlertUtil.error("Validation", "Select a valid customer.");
            return null;
        }
        int customerId = (customerIdObj == null) ? -1 : customerIdObj;

        String typeLabel = roomTypeBox.getValue();
        Integer typeIdObj = (typeLabel == null) ? null : roomTypeLabelToId.get(typeLabel);
        if (typeIdObj == null) {
            if (strictValidation) AlertUtil.error("Validation", "Select a room type.");
            return null;
        }
        int roomTypeId = typeIdObj;

        Integer hoursObj = ParseUtil.parsePositiveIntOrNull(hoursField.getText());
        if (hoursObj == null) {
            if (strictValidation) AlertUtil.error("Validation", "Duration must be a positive number.");
            return null;
        }
        int hours = hoursObj;

        LocalDate d = startDatePicker.getValue();
        if (d == null) {
            if (strictValidation) AlertUtil.error("Validation", "Select a start date.");
            return null;
        }

        LocalTime t = ParseUtil.parseTimeHHmmOrNull(startTimeField.getText());
        if (t == null) {
            if (strictValidation) AlertUtil.error("Validation", "Start time must be HH:mm مثل 14:00");
            return null;
        }

        LocalDateTime start = LocalDateTime.of(d, t);
        LocalDateTime end = start.plusHours(hours);

        String method = paymentMethodBox.getValue();
        if (method == null || method.trim().isEmpty()) method = "CASH";
        method = method.trim().toUpperCase();
        if (!method.equals("CASH") && !method.equals("CARD")) {
            if (strictValidation) AlertUtil.error("Validation", "Payment method must be CASH or CARD.");
            return null;
        }

        double rate = RoomTypeDAO.getHourlyRate(roomTypeId);
        double amount = rate * hours;

        return new ParsedInput(customerId, roomTypeId, start, end, amount, method);
    }

    private static class ParsedInput {
        final int customerId;
        final int roomTypeId;
        final LocalDateTime start;
        final LocalDateTime end;
        final double amount;
        final String paymentMethod;

        ParsedInput(int customerId, int roomTypeId, LocalDateTime start, LocalDateTime end, double amount, String paymentMethod) {
            this.customerId = customerId;
            this.roomTypeId = roomTypeId;
            this.start = start;
            this.end = end;
            this.amount = amount;
            this.paymentMethod = paymentMethod;
        }
    }

    public void goBack() {
        Navigator.backOrDashboard();
    }
}
