package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import com.ecoloop.ecoloop.model.Utilisateur;
import com.ecoloop.ecoloop.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import java.io.IOException;

public class CitoyenDashboardController {

    @FXML
    private void handleNotifications() {
        Utilisateur u = new AuthService().getUtilisateurConnecte();
        String texte = "Aucune notification.";
        if (u != null && !u.getNotifications().isEmpty()) {
            texte = String.join("\n\n", u.getNotifications());
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notifications");
        alert.setHeaderText(null);
        alert.setContentText(texte);
        alert.showAndWait();
    }

    @FXML
    private void handleDeconnexion() throws IOException {
        new AuthService().deconnecter();
        Main.changerVue("view/connexion-view.fxml");
    }
}