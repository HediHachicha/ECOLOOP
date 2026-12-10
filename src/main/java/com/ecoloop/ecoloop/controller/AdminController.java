package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

public class AdminController {

    @FXML private TextField txtNomAgent, txtPrenomAgent, txtEmailAgent, txtMatriculeAgent, txtZoneAgent, txtVehiculeAgent;
    @FXML private PasswordField txtMdpAgent;
    @FXML private TableView<?> tableUtilisateurs;

    @FXML private TextField txtNomCategorie, txtTauxEP;
    @FXML private TableView<?> tableCategories;

    @FXML private TextField txtNomPoint, txtAdressePoint, txtVillePoint;
    @FXML private TableView<?> tablePointsCollecte;

    @FXML private TextField txtNomRecompense, txtDescRecompense, txtCoutEP, txtStockRecompense;
    @FXML private TableView<?> tableRecompenses;

    @FXML private Label lblStatUtilisateurs, lblStatSignalements, lblStatDepots, lblStatEP;

    @FXML
    private void handleAjouterAgent() {
        if (txtNomAgent.getText().isBlank() || txtEmailAgent.getText().isBlank() || txtMdpAgent.getText().isBlank()) {
            afficherAlerte("Champs manquants", "Veuillez remplir le nom, l'email et le mot de passe.");
            return;
        }
        // TODO: appeler adminService.ajouterAgentMunicipal(...) dès que Utilisateur/AgentMunicipal sont poussés
    }

    @FXML private void handleToggleActifUtilisateur() { /* TODO */ }
    @FXML private void handleSupprimerUtilisateur() { /* TODO */ }

    @FXML
    private void handleAjouterCategorie() {
        try {
            double taux = Double.parseDouble(txtTauxEP.getText());
            if (taux <= 0 || txtNomCategorie.getText().isBlank()) {
                afficherAlerte("Saisie invalide", "Indiquez un nom et un taux positif.");
                return;
            }
            // TODO: appeler adminService.ajouterTypeDechet(txtNomCategorie.getText(), taux)
        } catch (NumberFormatException e) {
            afficherAlerte("Format invalide", "Le taux EP doit être un nombre.");
        }
    }

    @FXML private void handleModifierBareme() { /* TODO */ }
    @FXML private void handleSupprimerCategorie() { /* TODO */ }
    @FXML private void handleAjouterPoint() { /* TODO */ }
    @FXML private void handleSupprimerPoint() { /* TODO */ }
    @FXML private void handleAjouterRecompense() { /* TODO */ }
    @FXML private void handleMajStock() { /* TODO */ }
    @FXML private void handleSupprimerRecompense() { /* TODO */ }
    @FXML private void handleActualiserStats() { /* TODO */ }

    @FXML
    private void handleDeconnexion() throws IOException {
        Main.changerVue("view/login.fxml");
    }

    private void afficherAlerte(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}