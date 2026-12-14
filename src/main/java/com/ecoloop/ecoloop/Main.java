package com.ecoloop.ecoloop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {
    private static Stage primaryStage;
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("ECOLOOP - Gestion intelligente de déchets");
        changerVue("view/connexion-view.fxml");
        primaryStage.show();
    }
    public static void changerVue(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxml));
        Scene scene = new Scene(loader.load());
        URL css = Main.class.getResource("view/style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
