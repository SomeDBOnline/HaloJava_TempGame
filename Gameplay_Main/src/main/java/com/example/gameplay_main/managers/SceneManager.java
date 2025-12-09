package com.example.gameplay_main.managers;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneManager {

    private static Stage mainStage;

    public static void setStage(Stage stage) {
        mainStage = stage;
    }

    public static void setScene(Scene scene) {

        // Save current window size BEFORE changing scene
        double w = mainStage.getWidth();
        double h = mainStage.getHeight();

        mainStage.setScene(scene);

        // Apply old window size to new scene
        mainStage.setWidth(w);
        mainStage.setHeight(h);

        mainStage.show();
    }
}