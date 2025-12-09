package com.example.gameplay_main.game;

import javafx.geometry.Bounds;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class Bullet {

    private final ImageView sprite = new ImageView();
    private final Pane layer;

    private double x, y;
    private double speed = 12;
    private double directionX;
    private double directionY;

    public Bullet(Pane layer, double startX, double startY, double dirX, double dirY) {
        this.layer = layer;

        this.x = startX;
        this.y = startY;

        this.directionX = dirX;
        this.directionY = dirY;

        sprite.setFitWidth(10);
        sprite.setFitHeight(4);
        sprite.setStyle("-fx-background-color: white;");

        sprite.setTranslateX(x);
        sprite.setTranslateY(y);

        layer.getChildren().add(sprite);
    }

    public void update() {
        x += directionX * speed;
        y += directionY * speed;

        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
    }

    public boolean isOutOfBounds() {
        Bounds bounds = layer.getBoundsInLocal();
        return x < 0 || y < 0 || x > bounds.getWidth() || y > bounds.getHeight();
    }

    public void destroy() {
        layer.getChildren().remove(sprite);
    }

    // -----------------------
// NEW SHOOTING VARIABLES
// -----------------------
    private int ammo = 30;
    private final int maxAmmo = 30;

    private long lastShotTime = 0;
    private final long fireDelayNs = 333_000_000; // 3 bullets per second

    private boolean reloading = false;
    private long reloadStart = 0;
    private final long reloadTimeNs = 1_000_000_000; // 1 second reload

    private final java.util.List<Bullet> bullets = new java.util.ArrayList<>();

}
