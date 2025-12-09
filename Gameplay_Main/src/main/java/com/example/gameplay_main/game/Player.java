package com.example.gameplay_main.game;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Player {

    public static class Bullet {
        public final Rectangle rect;
        public final boolean directionRight;

        public Bullet(Rectangle rect, boolean directionRight) {
            this.rect = rect;
            this.directionRight = directionRight;
        }
    }

    private final ImageView sprite = new ImageView();
    public final Pane layer;
    private double x, y;
    private double speed = 5.0;
    private boolean up, down, left, right;
    private boolean facingRight = true;
    private boolean frozen = false;

    private final Image idleSheet = new Image("/assets/ODST_Idle.png");
    private final Image walkSheet = new Image("/assets/ODST_Walk.png");
    private final Image shootSheet = new Image("/assets/ODST_Shoot.png");
    private final Image reloadSheet = new Image("/assets/ODST_Reload.png");

    private int frame = 0;
    private long lastFrameTime = 0;
    private final int frameWidth = 100;
    private final int frameHeight = 100;

    private final int totalIdleFrames = 6;
    private final int totalWalkFrames = 4;
    private final int totalShootFrames = 2;
    private final int totalReloadFrames = 7;

    private boolean shooting = false;
    private boolean reloading = false;
    private int ammo = 30;
    private final int maxAmmo = 30;
    private long lastShotTime = 0;

    private final Text ammoText = new Text();
    private final List<Bullet> bullets = new ArrayList<>();

    public Player(Pane layer) {
        this.layer = layer;

        this.x = layer.getWidth() / 2.0 - frameWidth / 2.0;
        this.y = layer.getHeight() / 2.0 - frameHeight / 2.0;

        sprite.setImage(idleSheet);
        sprite.setViewport(new Rectangle2D(0, 0, frameWidth, frameHeight));
        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
        layer.getChildren().add(sprite);

        ammoText.setFill(Color.YELLOW);
        ammoText.setFont(Font.font("Arial", 30));
        ammoText.setTranslateX(20);
        ammoText.setTranslateY(40);
        layer.getChildren().add(ammoText);

        startLoop();
    }

    public void setUp(boolean v) { up = v; }
    public void setDown(boolean v) { down = v; }
    public void setLeft(boolean v) { left = v; }
    public void setRight(boolean v) { right = v; }
    public void shootPressed() { shooting = true; }
    public void shootReleased() { shooting = false; }
    public void reload() { startReload(); }

    private void startLoop() {
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!frozen) {
                    update();
                    animate(now);
                    updateBullets();
                    ammoText.setText("AMMO: " + ammo);
                    keepInsideWindow();
                }
            }
        }.start();
    }

    private void update() {
        if (left) { x -= speed; facingRight = false; }
        if (right) { x += speed; facingRight = true; }

        double minY = layer.getHeight() * 0.25;
        double maxY = layer.getHeight() * 0.75 - frameHeight;
        if (up) y -= speed;
        if (down) y += speed;
        if (y < minY) y = minY;
        if (y > maxY) y = maxY;

        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
        sprite.setScaleX(facingRight ? 1 : -1);

        if (shooting && !reloading && ammo > 0) shoot();
        if (ammo <= 0 && !reloading) startReload();
    }

    private void animate(long now) {
        Image currentSheet;
        int frameCount;

        if (reloading) {
            currentSheet = reloadSheet;
            frameCount = totalReloadFrames;
            if (frame >= totalReloadFrames - 1) {
                reloading = false;
                ammo = maxAmmo;
                frame = 0;
            }
        } else if (shooting) {
            currentSheet = shootSheet;
            frameCount = totalShootFrames;
        } else if (up || down || left || right) {
            currentSheet = walkSheet;
            frameCount = totalWalkFrames;
        } else {
            currentSheet = idleSheet;
            frameCount = totalIdleFrames;
        }

        if (sprite.getImage() != currentSheet) frame = 0;
        sprite.setImage(currentSheet);

        if (now - lastFrameTime > 120_000_000) {
            frame = (frame + 1) % frameCount;
            lastFrameTime = now;
        }

        sprite.setViewport(new Rectangle2D(frame * frameWidth, 0, frameWidth, frameHeight));
    }

    private void shoot() {
        long now = System.currentTimeMillis();
        if (now - lastShotTime < 333) return;
        lastShotTime = now;

        ammo--;
        double bulletX = x + (facingRight ? frameWidth : 0);
        double bulletY = y + frameHeight / 2.0 - 2;
        Rectangle rect = new Rectangle(10, 4, Color.DARKGOLDENROD);
        rect.setTranslateX(bulletX);
        rect.setTranslateY(bulletY);
        layer.getChildren().add(rect);

        bullets.add(new Bullet(rect, facingRight));
    }

    private void updateBullets() {
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            b.rect.setTranslateX(b.rect.getTranslateX() + (b.directionRight ? 10 : -10));
            if (b.rect.getTranslateX() < 0 || b.rect.getTranslateX() > layer.getWidth()) {
                layer.getChildren().remove(b.rect);
                it.remove();
            }
        }
    }

    private void startReload() { reloading = true; frame = 0; }

    private void keepInsideWindow() {
        double maxX = layer.getWidth() - frameWidth;
        if (x < 0) x = 0;
        if (x > maxX) x = maxX;
    }

    public List<Bullet> getBullets() { return bullets; }

    // Stop when lose
    public void freeze() { frozen = true; }

    public List<Rectangle2D> getBulletHitboxes() {
        List<Rectangle2D> hitboxes = new ArrayList<>();
        for (Bullet b : bullets) {
            hitboxes.add(new Rectangle2D(b.rect.getTranslateX(), b.rect.getTranslateY(), b.rect.getWidth(), b.rect.getHeight()));
        }
        return hitboxes;
    }

    // Bullet Hitboxes
    public boolean removeFirstBulletIntersecting(Rectangle2D hitbox) {
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) {
            Bullet b = it.next();
            Rectangle2D bBox = new Rectangle2D(b.rect.getTranslateX(), b.rect.getTranslateY(), b.rect.getWidth(), b.rect.getHeight());
            if (bBox.intersects(hitbox)) {
                layer.getChildren().remove(b.rect);
                it.remove();
                return true;
            }
        }
        return false;
    }

}