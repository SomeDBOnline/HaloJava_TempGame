package com.example.gameplay_main.scenes;

import com.example.gameplay_main.managers.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CampaignMenu {

    public static Scene create() {

        // Load background image (optional, can be same as main menu)
        Image bgImage = new Image("/assets/campaign_image_placeholder.png");
        ImageView bgView = new ImageView(bgImage);
        bgView.setFitWidth(1920);
        bgView.setFitHeight(1080);
        bgView.setPreserveRatio(false);
        bgView.setSmooth(false);

        // Back button
        Button backBtn = new Button("Back");
        backBtn.setOnAction(e -> SceneManager.setScene(MainMenu.create()));

        VBox buttonBox = new VBox(backBtn);
        buttonBox.setAlignment(Pos.BOTTOM_CENTER);
        buttonBox.setTranslateY(-50); // move up slightly from bottom

        // Stack layers: background, help image, button
        StackPane root = new StackPane(bgView, buttonBox);

        Scene scene = new Scene(root);

        // Bind background to fullscreen if needed
        bgView.fitWidthProperty().bind(scene.widthProperty());
        bgView.fitHeightProperty().bind(scene.heightProperty());

        return scene;
    }
}
