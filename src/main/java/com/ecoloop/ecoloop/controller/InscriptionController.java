package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.service.AuthService;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class InscriptionController {

    @FXML
    private TextField prenomField;

    @FXML
    private TextField nomField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField telephoneField;

    @FXML
    private TextField adresseField;

    @FXML
    private TextField quartierField;

    @FXML
    private PasswordField motDePasseField;

    @FXML
    private PasswordField confirmationField;

    @FXML
    private Label messageLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void handleInscription() {
        String motDePasse = motDePasseField.getText();
        String confirmation = confirmationField.getText();

        if (motDePasse == null || !motDePasse.equals(confirmation)) {
            afficherMessage("Les deux mots de passe ne correspondent pas.", true);
            return;
        }

        try {
            Citoyen citoyen = authService.inscrireCitoyen(
                    nomField.getText(),
                    prenomField.getText(),
                    emailField.getText(),
                    motDePasse,
                    telephoneField.getText(),
                    adresseField.getText(),
                    quartierField.getText()
            );

            afficherMessage("Compte créé avec succès pour " + citoyen.getNomComplet()
                    + " ! Vous pouvez maintenant vous connecter.", false);
            viderFormulaire();
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), true);
        }
    }

    @FXML
    public void handleRetourConnexion() {
        try {
            URL ressource = getClass().getResource("/com/ecoloop/ecoloop/view/connexion-view.fxml");
            if (ressource == null) {
                afficherMessage("Vue connexion-view.fxml introuvable.", true);
                return;
            }
            FXMLLoader loader = new FXMLLoader(ressource);
            Parent racine = loader.load();
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setTitle("ECOLOOP — Connexion");
            stage.setScene(new Scene(racine));
            stage.centerOnScreen();
        } catch (IOException e) {
            afficherMessage("Erreur de navigation : " + e.getMessage(), true);
        }
    }

    private void viderFormulaire() {
        prenomField.clear();
        nomField.clear();
        emailField.clear();
        telephoneField.clear();
        adresseField.clear();
        quartierField.clear();
        motDePasseField.clear();
        confirmationField.clear();
    }

    private void afficherMessage(String texte, boolean estErreur) {
        messageLabel.setText(texte);
        if (estErreur) {
            messageLabel.setStyle("-fx-text-fill: #C62828; -fx-background-color: #FFEBEE; -fx-padding: 8 12; -fx-background-radius: 6; -fx-font-size: 12px;");
        } else {
            messageLabel.setStyle("-fx-text-fill: #1B5E20; -fx-background-color: #E8F5E9; -fx-padding: 8 12; -fx-background-radius: 6; -fx-font-size: 12px;");
        }
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }
}