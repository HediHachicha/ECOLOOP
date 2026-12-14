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
import javafx.scene.control.Alert;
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

        if (Utilisateur.ROLE_ADMIN.equals(role)) {
            chargerVue("/com/ecoloop/ecoloop/view/adminDashboard.fxml",
                    "ECOLOOP — Espace Administrateur (" + utilisateur.getNomComplet() + ")");
        } else if (Utilisateur.ROLE_AGENT.equals(role)) {
            URL vueAgent = getClass().getResource("/com/ecoloop/ecoloop/view/agentDashboard.fxml");
            if (vueAgent != null) {
                chargerVue("/com/ecoloop/ecoloop/view/agentDashboard.fxml",
                        "ECOLOOP — Espace Agent Municipal (" + utilisateur.getNomComplet() + ")");
            } else {
                chargerVue("/com/ecoloop/ecoloop/view/depot-view.fxml",
                        "ECOLOOP — Espace Agent Municipal (" + utilisateur.getNomComplet() + ")");
            }
        } else if (Utilisateur.ROLE_CITOYEN.equals(role)) {
            URL vueCitoyen = getClass().getResource("/com/ecoloop/ecoloop/view/citoyenDashboard.fxml");
            if (vueCitoyen != null) {
                chargerVue("/com/ecoloop/ecoloop/view/citoyenDashboard.fxml",
                        "ECOLOOP — Espace Citoyen (" + utilisateur.getNomComplet() + ")");
            } else {
                chargerVueRecompenses((Citoyen) utilisateur);
            }
        } else {
            afficherErreur("Rôle utilisateur non reconnu : " + role);
        }
    }
    private void chargerVueRecompenses(Citoyen citoyen) {
        try {
            URL ressource = getClass().getResource("/com/ecoloop/ecoloop/view/recompense-view.fxml");
            if (ressource == null) {
                afficherInfoConnexion(citoyen);
                return;
            }
            FXMLLoader loader = new FXMLLoader(ressource);
            Parent racine = loader.load();

            RecompenseController controller = loader.getController();
            controller.init(citoyen);

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle("ECOLOOP — Espace Citoyen (" + citoyen.getNomComplet() + ")");
            stage.setScene(new Scene(racine, 900, 620));
            stage.centerOnScreen();
        } catch (IOException e) {
            afficherErreur("Erreur lors du chargement de l'espace Citoyen : " + e.getMessage());
        }
    }
    private void chargerVueDepot(AgentMunicipal agent) {
        try {
            URL ressource = getClass().getResource("/com/ecoloop/ecoloop/view/depot-view.fxml");
            if (ressource == null) {
                afficherErreur("Vue introuvable : /com/ecoloop/ecoloop/view/depot-view.fxml");
                return;
            }
            FXMLLoader loader = new FXMLLoader(ressource);
            Parent racine = loader.load();

            DepotController controller = loader.getController();
            controller.init(AdminService.getDepotServicePartage(), agent, this::chercherCitoyenParEmail);

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle("ECOLOOP — Espace Agent Municipal (" + agent.getNomComplet() + ")");
            stage.setScene(new Scene(racine, 950, 650));
            stage.centerOnScreen();
        } catch (IOException e) {
            afficherErreur("Erreur lors du chargement de l'espace Agent : " + e.getMessage());
        }
    }

    private Citoyen chercherCitoyenParEmail(String email) {
        for (Utilisateur u : authService.getUtilisateurs()) {
            if (u instanceof Citoyen && u.getEmail().equalsIgnoreCase(email.trim())) {
                return (Citoyen) u;
            }
        }
        return null;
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

    private void afficherInfoConnexion(Utilisateur utilisateur) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Connexion réussie");
        alert.setHeaderText("Bienvenue " + utilisateur.getNomComplet());
        alert.setContentText("Vous êtes connecté avec le rôle : " + utilisateur.getRole()
                + "\n(L'écran citoyenDashboard.fxml sera affiché dès son intégration).");
        alert.showAndWait();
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