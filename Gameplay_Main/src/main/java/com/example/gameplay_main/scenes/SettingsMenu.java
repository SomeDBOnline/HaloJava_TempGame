package com.example.gameplay_main.scenes;

import com.example.gameplay_main.managers.GlobalMusicManager;
import com.example.gameplay_main.managers.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SettingsMenu {

    private static final int MAX_FILES = 5;
    private static final List<File> musicFiles = new ArrayList<>();
    private static MediaPlayer mediaPlayer;
    private static Label nowPlayingLabel = new Label("Now Playing: None");


    public static Scene create() {

        nowPlayingLabel.setStyle(
                "-fx-text-fill: #00ff66; -fx-font-size: 20px; -fx-font-weight: bold;"
        );

        // Background image
        Image bgImage = new Image("/assets/settings_menu_bg.png");
        ImageView bgView = new ImageView(bgImage);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(false);

        StackPane root = new StackPane(bgView);
        Scene scene = new Scene(root);

        bgView.fitWidthProperty().bind(scene.widthProperty());
        bgView.fitHeightProperty().bind(scene.heightProperty());

        // Layout
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(20));

        // Buttons
        Button loadBtn = new Button("Add MP3");
        Button playBtn = new Button("Play Selected");
        Button stopBtn = new Button("Stop");
        Button backBtn = new Button("Back to Menu");
        Button removeBtn = new Button("Remove Selected");

        // List of files
        // List of files
        ListView<String> musicList = new ListView<>();
        musicList.setMaxHeight(200);
        musicList.setMaxWidth(400);

// Repopulate list when entering settings
        for (File file : musicFiles) {
            musicList.getItems().add(file.getName());
        }

        // Load MP3
        loadBtn.setOnAction(e -> {
            if (musicFiles.size() >= MAX_FILES) {
                showAlert("Limit Reached", "You can only load up to 5 songs.");
                return;
            }

            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose MP3 File");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("MP3 files", "*.mp3"));

            File selected = chooser.showOpenDialog(null);
            if (selected != null) {
                musicFiles.add(selected);
                musicList.getItems().add(selected.getName());
            }
        });

        // Play selected
        playBtn.setOnAction(e -> {
            int index = musicList.getSelectionModel().getSelectedIndex();
            if (index == -1) {
                showAlert("No Selection", "Please select a song to play.");
                return;
            }

            File file = musicFiles.get(index);

            if (mediaPlayer != null) {
                mediaPlayer.stop();
            }

            Media media = new Media(file.toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE); // <-- LOOP FOREVER

            // Stop default theme first
            GlobalMusicManager.pauseBackgroundMusic();

// Play custom song
            mediaPlayer.play();

            nowPlayingLabel.setText("Now Playing: " + file.getName());
        });

        // Stop
        stopBtn.setOnAction(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
                GlobalMusicManager.resumeBackgroundMusic();
                nowPlayingLabel.setText("Now Playing: None");
            }
        });

        // Back
        backBtn.setOnAction(e -> SceneManager.setScene(MainMenu.create()));

        layout.getChildren().addAll(
                new Label("Music Settings"),
                nowPlayingLabel,
                musicList,
                loadBtn,
                playBtn,
                stopBtn,
                removeBtn,
                backBtn
        );

        // Remove song
        removeBtn.setOnAction(e -> {
            int index = musicList.getSelectionModel().getSelectedIndex();

            if (index == -1) {
                showAlert("No Selection", "Please select a song to remove.");
                return;
            }

            // Stop if removing the currently playing song
            if (mediaPlayer != null) {
                File playingFile = musicFiles.get(index);
                String nowPlaying = nowPlayingLabel.getText().replace("Now Playing: ", "");
                if (playingFile.getName().equals(nowPlaying)) {
                    mediaPlayer.stop();
                    GlobalMusicManager.resumeBackgroundMusic();
                    nowPlayingLabel.setText("Now Playing: None");
                }
            }

            // Remove from lists
            musicFiles.remove(index);
            musicList.getItems().remove(index);
        });

        root.getChildren().add(layout);

        return scene;
    }

    private static void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setTitle(title);
        a.setContentText(message);
        a.showAndWait();
    }
}