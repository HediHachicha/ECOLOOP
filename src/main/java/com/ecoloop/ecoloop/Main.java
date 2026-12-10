package com.ecoloop.ecoloop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Main extends Application {
    private static Stage primaryStage;
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("ECOLOOP - Gestion intelligente de déchets");
        // Temporaire, à remplacer par "view/login.fxml" lors de sa implementation
        changerVue("view/admin_dashboard.fxml");
        primaryStage.show();
    }
    public static void changerVue(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxml));
        Scene scene = new Scene(loader.load(), 1000,1000);
        primaryStage.setScene(scene);
    }
    public static void main(String[] args) {
        launch(args);
    }
}
