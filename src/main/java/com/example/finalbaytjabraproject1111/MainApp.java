package com.example.finalbaytjabraproject1111;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        com.example.finalbaytjabraproject1111.util.Navigator.init(stage);

        com.example.finalbaytjabraproject1111.util.Navigator.goTo(
                "/login.fxml",
                "Login",
                false
        );

        stage.show();
    }


    public static void main(String[] args) {
        launch();
    }
}
