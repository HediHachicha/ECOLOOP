package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import com.ecoloop.ecoloop.model.*;
import com.ecoloop.ecoloop.service.*;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ConnexionController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField motDePasseField;

    @FXML
    private Label erreurLabel;

    @FXML
    private Button connexionButton;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleConnexion() {
        masquerErreur();

        String email = emailField.getText();
        String motDePasse = motDePasseField.getText();

        try {
            Utilisateur utilisateur = authService.connecter(email, motDePasse);
            redirigerSelonRole(utilisateur);
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
        }
    }

    private void redirigerSelonRole(Utilisateur utilisateur) {
        String role = utilisateur.getRole();
        String nom = utilisateur.getNomComplet();

        if (Utilisateur.ROLE_ADMIN.equals(role)) {
            chargerVue("/com/ecoloop/ecoloop/view/adminDashboard.fxml",
                    "ECOLOOP — Espace Administrateur (" + nom + ")");
        } else if (Utilisateur.ROLE_AGENT.equals(role)) {
            chargerVue("/com/ecoloop/ecoloop/view/agentDashboard.fxml",
                    "ECOLOOP — Espace Agent Municipal (" + nom + ")");
        } else if (Utilisateur.ROLE_CITOYEN.equals(role)) {
            chargerVue("/com/ecoloop/ecoloop/view/citoyenDashboard.fxml",
                    "ECOLOOP — Espace Citoyen (" + nom + ")");
        } else {
            afficherErreur("Rôle utilisateur non reconnu : " + role);
        }
    }

    @FXML
    public void handleAllerInscription() {
        chargerVue("/com/ecoloop/ecoloop/view/inscription-view.fxml", "ECOLOOP — Inscription Citoyenne");
    }

    private void chargerVue(String cheminFxml, String titreFenetre) {
        try {
            URL ressource = getClass().getResource(cheminFxml);
            if (ressource == null) {
                afficherErreur("Vue introuvable : " + cheminFxml);
                return;
            }
            FXMLLoader loader = new FXMLLoader(ressource);
            Parent racine = loader.load();
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle(titreFenetre);
            stage.setScene(new Scene(racine));
            URL css = Main.class.getResource("view/style.css");
            if (css != null) {
                stage.getScene().getStylesheets().add(css.toExternalForm());
            }
            stage.centerOnScreen();
        } catch (IOException e) {
            afficherErreur("Erreur lors du chargement de l'écran : " + e.getMessage());
        }
    }

    private void afficherErreur(String message) {
        erreurLabel.setText(message);
        erreurLabel.setVisible(true);
        erreurLabel.setManaged(true);
    }

    private void masquerErreur() {
        erreurLabel.setText("");
        erreurLabel.setVisible(false);
        erreurLabel.setManaged(false);
    }
}