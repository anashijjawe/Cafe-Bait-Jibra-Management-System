package com.example.finalbaytjabraproject1111.controller;

import com.example.finalbaytjabraproject1111.dao.LoginDAO;
import com.example.finalbaytjabraproject1111.util.Navigator;
import com.example.finalbaytjabraproject1111.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label statusLabel;

    @FXML
    public void handleLogin() {

        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            return;
        }

        String role = LoginDAO.authenticate(username, password);
        if (role == null) {
            statusLabel.setText("Invalid username or password");
            return;
        }

        Session.setRole(role);
        Navigator.init((javafx.stage.Stage) usernameField.getScene().getWindow());
        Navigator.clearHistory();
        Navigator.goTo(Session.dashboardFxml(), Session.dashboardTitle(), false);
    }
}
