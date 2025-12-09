package com.example.gameplay_main.scenes;

import com.example.gameplay_main.game.Enemy;
import com.example.gameplay_main.game.Player;
import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.List;

public class ArcadeModeScreen {

    private static Player player;
    private static Enemy leftEnemy;
    private static Enemy rightEnemy;
    private static int enemiesKilled = 0;
    private static boolean gameOver = false;
    private static long lastSpawnTime = 0;

    public static Scene create() {
        Image bgImage = new Image("/assets/level1_bg.png");
        ImageView bgView = new ImageView(bgImage);
        bgView.setFitWidth(1280);
        bgView.setFitHeight(720);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(false);

        Pane gameLayer = new Pane();
        StackPane root = new StackPane(bgView, gameLayer);
        Scene scene = new Scene(root, 1280, 720);

        bgView.fitWidthProperty().bind(scene.widthProperty());
        bgView.fitHeightProperty().bind(scene.heightProperty());

        player = new Player(gameLayer);

        Text gameOverText = new Text();
        gameOverText.setFont(Font.font("Arial", 60));
        gameOverText.setFill(Color.RED);
        gameOverText.setTranslateX(0);
        gameOverText.setTranslateY(0);
        gameLayer.getChildren().add(gameOverText);

        // Game Loop
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (gameOver) return;

                spawnEnemies();

                checkHits();

                checkGameOver(gameOverText);
            }
        }.start();

        // Keybinds
        scene.setOnKeyPressed(e -> {
            switch (e.getCode()) {
                case W -> player.setUp(true);
                case S -> player.setDown(true);
                case A -> player.setLeft(true);
                case D -> player.setRight(true);
                case SPACE -> player.shootPressed();
                case R -> player.reload();
            }
        });

        scene.setOnKeyReleased(e -> {
            switch (e.getCode()) {
                case W -> player.setUp(false);
                case S -> player.setDown(false);
                case A -> player.setLeft(false);
                case D -> player.setRight(false);
                case SPACE -> player.shootReleased();
            }
        });

        return scene;
    }

    private static void spawnEnemies() {
        long now = System.currentTimeMillis();
        if (now - lastSpawnTime > 10_000) {
            leftEnemy = new Enemy(player.layer, true, Math.random() < 0.5);
            rightEnemy = new Enemy(player.layer, false, Math.random() < 0.5);
            lastSpawnTime = now;
        }
    }

    private static void checkHits() {
        List<Rectangle2D> bulletHitboxes = player.getBulletHitboxes();
        if (leftEnemy != null && leftEnemy.isAlive()) {
            int hits = leftEnemy.checkHit(bulletHitboxes, player);
            enemiesKilled += hits;
        }
        if (rightEnemy != null && rightEnemy.isAlive()) {
            int hits = rightEnemy.checkHit(bulletHitboxes, player);
            enemiesKilled += hits;
        }
    }

    private static void checkGameOver(Text gameOverText) {
        boolean centerReached = false;
        double centerX = player.layer.getWidth() / 2.0 - 50;
        if (leftEnemy != null && leftEnemy.isAlive() && leftEnemy.getX() >= centerX) centerReached = true;
        if (rightEnemy != null && rightEnemy.isAlive() && rightEnemy.getX() <= centerX) centerReached = true;

        if (centerReached) {
            gameOver = true;
            if (leftEnemy != null) leftEnemy.freeze();
            if (rightEnemy != null) rightEnemy.freeze();
            player.shootReleased();
            gameOverText.setText("GAME OVER\nEnemies killed: " + enemiesKilled);
        }
    }
}
