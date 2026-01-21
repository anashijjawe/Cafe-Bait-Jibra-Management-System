package com.example.finalbaytjabraproject1111.util;

public class AppActions {

    private AppActions() {}

    public static void logout() {
        Session.clear();
        Navigator.clearHistory();
        Navigator.goTo("/login.fxml", "Login", false);
    }
}
