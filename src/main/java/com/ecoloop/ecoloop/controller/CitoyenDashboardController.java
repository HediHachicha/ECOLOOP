package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import com.ecoloop.ecoloop.service.AuthService;
import javafx.fxml.FXML;
import java.io.IOException;

public class CitoyenDashboardController {

    @FXML
    private void handleDeconnexion() throws IOException {
        new AuthService().deconnecter();
        Main.changerVue("view/connexion-view.fxml");
    }
}