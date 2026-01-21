package com.example.finalbaytjabraproject1111.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayDeque;
import java.util.Deque;

public class Navigator {

    private static final Deque<ViewState> history = new ArrayDeque<>();
    private static Stage primaryStage;

    private static class ViewState {
        final String fxml;
        final String title;

        ViewState(String fxml, String title) {
            this.fxml = fxml;
            this.title = title;
        }
    }

    public static void init(Stage stage) {
        primaryStage = stage;
        history.clear();
    }

    public static void goTo(String fxml, String title) {
        goTo(fxml, title, true);
    }

    public static void goTo(String fxml, String title, boolean pushCurrentToHistory) {
        ensureStage();

        if (pushCurrentToHistory) {
            String currentFxml = Session.getCurrentFxml();
            String currentTitle = primaryStage.getTitle();
            if (currentFxml != null) {
                history.push(new ViewState(currentFxml, currentTitle));
            }
        }

        loadScene(fxml, title);
    }

    public static void backOrDashboard() {
        ensureStage();

        if (!history.isEmpty()) {
            ViewState prev = history.pop();
            loadScene(prev.fxml, prev.title);
        } else {
            loadScene(Session.dashboardFxml(), Session.dashboardTitle());
        }
    }

    public static void clearHistory() {
        history.clear();
    }

    private static void loadScene(String fxml, String title) {
        try {
            URL url = Navigator.class.getResource(fxml);
            if (url == null) throw new RuntimeException("FXML not found: " + fxml);

            FXMLLoader loader = new FXMLLoader(url);
            Scene scene = new Scene(loader.load());

            primaryStage.setScene(scene);
            primaryStage.setTitle(title);

            Session.setCurrentFxml(fxml);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load scene: " + fxml + " | " + e.getMessage(), e);
        }
    }

    private static void ensureStage() {
        if (primaryStage == null) {
            throw new IllegalStateException("Navigator not initialized. Call Navigator.init(stage) in MainApp.");
        }
    }
}
