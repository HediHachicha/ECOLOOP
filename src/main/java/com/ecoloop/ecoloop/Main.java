
package com.ecoloop.ecoloop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;


public class Main extends Application {

    private static Stage primaryStage;

    // Chemins des ressources
    private static final String FXML_CONNEXION =
            "/com/ecoloop/ecoloop/view/connexion-view.fxml";

    private static final String CSS_STYLE =
            "/com/ecoloop/ecoloop/view/style.css";

    private static final String IMAGE_WELCOME =
            "/com/ecoloop/ecoloop/images/illustrations/welcome-recycling.png";

    @Override
    public void start(Stage stage) throws IOException {

        primaryStage = stage;

        primaryStage.setTitle(
                "ECOLOOP - Gestion intelligente de déchets"
        );

        URL iconUrl = Main.class.getResource("images/logo/ecoloop-app-icon.png");
        if (iconUrl != null) {
            primaryStage.getIcons().add(new Image(iconUrl.toExternalForm()));
        }

        // Vérification de l'image
        URL image = Main.class.getResource(IMAGE_WELCOME);

        System.out.println("========== ECOLOOP ==========");
        System.out.println("Image de bienvenue : " + image);

        if (image == null) {
            throw new IOException(
                    "Image introuvable : " + IMAGE_WELCOME
                    + "\nVérifie src/main/resources/com/ecoloop/ecoloop/images/illustrations/"
            );
        }

        // Chargement de la première interface
        changerVue(FXML_CONNEXION);

        primaryStage.show();
    }

    public static void changerVue(String fxml) throws IOException {

        System.out.println("Chargement de la vue : " + fxml);

        URL fxmlURL = Main.class.getResource(fxml);

        if (fxmlURL == null) {
            throw new IOException("Fichier FXML introuvable : " + fxml);
        }

        try {
            FXMLLoader loader = new FXMLLoader(fxmlURL);

            Scene scene = new Scene(loader.load());

            URL css = Main.class.getResource(CSS_STYLE);

            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }

            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();

            System.out.println("Vue chargée avec succès : " + fxml);

        } catch (Exception e) {
            System.err.println("ERREUR DE CHARGEMENT : " + fxml);
            e.printStackTrace();
            throw new IOException("Impossible de charger la vue : " + fxml, e);
        }
    }}