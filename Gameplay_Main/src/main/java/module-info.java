module com.example.gameplay_main {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires javafx.graphics;

    // Allow FXML reflection access
    opens com.example.gameplay_main to javafx.fxml;
    opens com.example.gameplay_main.managers to javafx.fxml;
    opens com.example.gameplay_main.scenes to javafx.fxml;
    opens com.example.gameplay_main.game to javafx.fxml;

    // Export your public API
    exports com.example.gameplay_main;
    exports com.example.gameplay_main.managers;
    exports com.example.gameplay_main.scenes;
    exports com.example.gameplay_main.game;
}