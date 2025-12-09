package com.example.gameplay_main.managers;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class GlobalMusicManager {

    private static MediaPlayer backgroundPlayer;

    public static void startBackgroundMusic() {
        if (backgroundPlayer != null) return; // Already playing

        try {
            Media media = new Media(GlobalMusicManager.class
                    .getResource("/assets/music/main_theme.mp3")
                    .toString());

            backgroundPlayer = new MediaPlayer(media);
            backgroundPlayer.setCycleCount(MediaPlayer.INDEFINITE); // Loop forever
            backgroundPlayer.setVolume(0.5); // Not too loud
            backgroundPlayer.play();

        } catch (Exception e) {
            System.out.println("Error: Cannot load default music");
            e.printStackTrace();
        }
    }

    public static void stopBackgroundMusic() {
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer = null;
        }
    }

    public static void pauseBackgroundMusic() {
        if (backgroundPlayer != null) {
            backgroundPlayer.pause();
        }
    }

    public static void resumeBackgroundMusic() {
        if (backgroundPlayer != null) {
            backgroundPlayer.play();
        }
    }
}
