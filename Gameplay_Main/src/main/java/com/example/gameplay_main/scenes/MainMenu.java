package com.example.gameplay_main.scenes;


import com.example.gameplay_main.scenes.CampaignMenu;
import com.example.gameplay_main.scenes.ArcadeModeScreen;
import com.example.gameplay_main.scenes.SettingsMenu;
import com.example.gameplay_main.scenes.HelpScreen;


import com.example.gameplay_main.managers.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainMenu {

    public static Scene create() {

        // -----------------------------
        // Load background image
        // -----------------------------
        Image bgImage = new Image("/assets/menu_bg_halo.png");
        ImageView bgView = new ImageView(bgImage);
        bgView.setPreserveRatio(false); // fill screen fully
        bgView.setSmooth(false);        // keeps pixel-art crisp

        // -----------------------------
        // Create buttons
        // -----------------------------
        Button campaignBtn = new Button("Campaign (Coming Soon!)");
        Button arcadeBtn = new Button("Arcade Mode");
        Button settingsBtn = new Button("Settings / Music");
        Button helpBtn = new Button("Help");
        Button exitBtn = new Button("Exit");

// Set the button actions
        campaignBtn.setOnAction(e -> SceneManager.setScene(CampaignMenu.create()));
        arcadeBtn.setOnAction(e -> SceneManager.setScene(ArcadeModeScreen.create()));
        settingsBtn.setOnAction(e -> SceneManager.setScene(SettingsMenu.create()));
        helpBtn.setOnAction(e -> SceneManager.setScene(HelpScreen.create()));
        exitBtn.setOnAction(e -> System.exit(0));

        // -----------------------------
        // VBox to hold buttons
        // -----------------------------
        VBox buttonBox = new VBox(20, campaignBtn, arcadeBtn, settingsBtn, helpBtn, exitBtn);
        buttonBox.setAlignment(Pos.TOP_CENTER);

        // -----------------------------
        // StackPane to layer background and buttons
        // -----------------------------
        StackPane root = new StackPane(bgView, buttonBox);

        // -----------------------------
        // Create scene
        // -----------------------------
        Scene scene = new Scene(root);

        // Bind background to scene size for fullscreen
        bgView.fitWidthProperty().bind(scene.widthProperty());
        bgView.fitHeightProperty().bind(scene.heightProperty());

        // Position buttons 60% down from top
        buttonBox.translateYProperty().bind(scene.heightProperty().multiply(0.6));

        return scene;
    }
}
