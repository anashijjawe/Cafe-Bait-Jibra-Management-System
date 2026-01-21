package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.CustomerDAO;
import com.example.finalbaytjabraproject1111.dao.LookupDAO;
import com.example.finalbaytjabraproject1111.dao.PrintingPricingDAO;
import com.example.finalbaytjabraproject1111.util.AlertUtil;
import com.example.finalbaytjabraproject1111.util.ParseUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.*;

public class PrintingOrderController {

    @FXML private ComboBox<String> customerBox;
    @FXML private ComboBox<String> paperTypeBox;
    @FXML private ComboBox<String> colorOptionBox;
    @FXML private ComboBox<String> paymentMethodBox;

    @FXML private TextField pageCountField;
    @FXML private CheckBox bindingBox;

    @FXML private DatePicker pickupDatePicker;
    @FXML private ComboBox<String> pickupHourBox;
    @FXML private ComboBox<String> pickupMinuteBox;

    @FXML private TextField notesField;
    @FXML private Label totalLabel;

    private final Map<String, Integer> customerLabelToId = new HashMap<>();
    private final Map<String, Integer> paperNameToId = new HashMap<>();
    private final Map<String, Integer> colorNameToId = new HashMap<>();

    @FXML
    public void initialize() {

        paymentMethodBox.setItems(FXCollections.observableArrayList("CASH", "CARD"));
        paymentMethodBox.setValue("CASH");

        pickupDatePicker.setValue(java.time.LocalDate.now());

        pickupHourBox.setItems(FXCollections.observableArrayList(buildHours()));
        pickupHourBox.setValue("12");

        pickupMinuteBox.setItems(FXCollections.observableArrayList("00", "15", "30", "45"));
        pickupMinuteBox.setValue("00");

        refreshCustomers();
        loadPaperTypes();
        loadColorOptions();

        pageCountField.setText("1");
        bindingBox.setSelected(false);

        pageCountField.textProperty().addListener((o, a, b) -> calculateTotal());
        bindingBox.selectedProperty().addListener((o, a, b) -> calculateTotal());
        paperTypeBox.valueProperty().addListener((o, a, b) -> calculateTotal());
        colorOptionBox.valueProperty().addListener((o, a, b) -> calculateTotal());

        calculateTotal();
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

    private void loadPaperTypes() {
        paperNameToId.clear();
        Map<Integer, String> map = LookupDAO.getPaperTypes();

        List<String> names = new ArrayList<>();
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            paperNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        paperTypeBox.setItems(FXCollections.observableArrayList(names));
        if (!names.isEmpty()) paperTypeBox.setValue(names.get(0));
    }

    private void loadColorOptions() {
        colorNameToId.clear();
        Map<Integer, String> map = LookupDAO.getColorOptions();

        List<String> names = new ArrayList<>();
        for (Map.Entry<Integer, String> e : map.entrySet()) {
            colorNameToId.put(e.getValue(), e.getKey());
            names.add(e.getValue());
        }

        colorOptionBox.setItems(FXCollections.observableArrayList(names));
        if (!names.isEmpty()) colorOptionBox.setValue(names.get(0));
    }

    public void calculateTotal() {

        Integer pagesObj = ParseUtil.parsePositiveIntOrNull(pageCountField.getText());
        if (pagesObj == null) {
            totalLabel.setText("0.00");
            return;
        }
        int pages = pagesObj;

        String paperName = paperTypeBox.getValue();
        String colorName = colorOptionBox.getValue();

        if (paperName == null || colorName == null) {
            totalLabel.setText("0.00");
            return;
        }

        Integer paperTypeId = paperNameToId.get(paperName);
        Integer colorId = colorNameToId.get(colorName);

        if (paperTypeId == null || colorId == null) {
            totalLabel.setText("0.00");
            return;
        }

        try {
            double pricePerPage = PrintingPricingDAO.getPricePerPage(paperTypeId, colorId);
            double bindingFee = PrintingPricingDAO.getFee("BINDING");

            double total = pages * pricePerPage;
            if (bindingBox.isSelected()) total += bindingFee;

            totalLabel.setText(String.format("%.2f", total));

        } catch (Exception ex) {
            totalLabel.setText("0.00");
            AlertUtil.error("Pricing Error", ex.getMessage());
        }
    }

    private List<String> buildHours() {
        List<String> list = new ArrayList<>();
        for (int i = 0; i < 24; i++) list.add(String.format("%02d", i));
        return list;
    }
}
