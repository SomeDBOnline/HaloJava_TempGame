package com.example.gameplay_main.game;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

import java.util.Iterator;
import java.util.List;

public class Enemy {

    private final Pane layer;
    private final ImageView sprite = new ImageView();
    private final Image walkSheet;
    private final Image idleSheet;

    private final int frameWidth = 100;
    private final int frameHeight = 100;
    private int frameIndex = 0;
    private long lastFrameTime = 0;
    private final int walkFrames = 4;
    private final int idleFrames = 6;

    private double x;
    private double y;
    private final boolean fromLeft;
    private boolean walkingToCenter = true;
    private final double speed = 1.2;

    private int hp = 10;
    private boolean frozen = false;

    public Enemy(Pane layer, boolean fromLeft, boolean elite) {
        this.layer = layer;
        this.fromLeft = fromLeft;

        // Load Sprites
        if (elite) {
            idleSheet = new Image(getClass().getResource("/assets/Elite_Idle.png").toExternalForm());
            walkSheet = new Image(getClass().getResource("/assets/Elite_Walk.png").toExternalForm());
        } else {
            idleSheet = new Image(getClass().getResource("/assets/Grunt_Idle.png").toExternalForm());
            walkSheet = new Image(getClass().getResource("/assets/Grunt_Walk.png").toExternalForm());
        }

        sprite.setImage(walkSheet);
        sprite.setViewport(new Rectangle2D(0, 0, frameWidth, frameHeight));
        sprite.setTranslateY(0);

        // Spawn and flip
        updateSpawnPosition();
        sprite.setScaleX(fromLeft ? -1 : 1);

        layer.getChildren().add(sprite);

        layer.widthProperty().addListener((obs, oldV, newV) -> updateSpawnPosition());
        layer.heightProperty().addListener((obs, oldV, newV) -> updateSpawnPosition());

        startLoop();
    }

    private void updateSpawnPosition() {
        x = fromLeft ? -frameWidth : layer.getWidth();
        y = Math.max(0, layer.getHeight() / 2.0 - frameHeight / 2.0);
        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
    }

    private void startLoop() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!frozen) {
                    moveTowardCenter();
                    animateWalk(now);
                }
            }
        }.start();
    }

    private void moveTowardCenter() {
        double centerX = layer.getWidth() / 2.0 - frameWidth / 2.0;
        if (walkingToCenter) {
            if (fromLeft) {
                x += speed;
                if (x >= centerX) { x = centerX; walkingToCenter = false; }
            } else {
                x -= speed;
                if (x <= centerX) { x = centerX; walkingToCenter = false; }
            }
            sprite.setTranslateX(x);
        }
    }

    private void animateWalk(long now) {
        boolean moving = walkingToCenter;
        Image sheet = moving ? walkSheet : idleSheet;
        int frames = moving ? walkFrames : idleFrames;

        if (sprite.getImage() != sheet) {
            sprite.setImage(sheet);
            frameIndex = 0;
        }

        if (now - lastFrameTime > 120_000_000L) {
            frameIndex = (frameIndex + 1) % frames;
            lastFrameTime = now;
        }

        sprite.setViewport(new Rectangle2D(frameIndex * frameWidth, 0, frameWidth, frameHeight));
    }

    // Check hits
    public int checkHit(List<Rectangle2D> bulletHitboxes, Player player) {
        int hits = 0;
        Rectangle2D bounds = new Rectangle2D(x, y, frameWidth, frameHeight);

        Iterator<Rectangle2D> it = bulletHitboxes.iterator();
        while (it.hasNext()) {
            Rectangle2D b = it.next();
            if (bounds.intersects(b)) {
                boolean removed = player.removeFirstBulletIntersecting(b);
                if (removed) {
                    hits++;
                    hp--;
                    if (hp <= 0) {
                        layer.getChildren().remove(sprite);
                        break;
                    }
                }
            }
        }
        return hits;
    }

    public boolean isAlive() { return hp > 0; }

    public double getX() { return x; }

    public void freeze() { frozen = true; }
}
