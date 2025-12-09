package com.example.gameplay_main;

import com.example.gameplay_main.managers.GlobalMusicManager;
import com.example.gameplay_main.managers.SceneManager;
import com.example.gameplay_main.scenes.MainMenu;
import javafx.application.Application;
import javafx.stage.Stage;


public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) {
        SceneManager.setStage(stage);
        stage.setTitle("My Game");
        SceneManager.setScene(MainMenu.create());
        GlobalMusicManager.startBackgroundMusic();
    }

    public static void main(String[] args) {
        launch();
    }
}
