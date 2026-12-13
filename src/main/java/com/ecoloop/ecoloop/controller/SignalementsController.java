package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Signalement;
import com.ecoloop.ecoloop.model.TypeDechet;
import com.ecoloop.ecoloop.model.Utilisateur;
import com.ecoloop.ecoloop.service.AuthService;
import com.ecoloop.ecoloop.service.DepotService;
import com.ecoloop.ecoloop.service.SignalementService;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class SignalementsController {

    // Chaque @FXML correspond à un fx:id du fichier FXML (même nom exactement)
    @FXML private ComboBox<TypeDechet> cbCategorie;
    @FXML private TextField tfLocalisation;
    @FXML private TextArea taDescription;
    @FXML private Label lblPhoto;
    @FXML private Label lblMessage;
    @FXML private TableView<Signalement> tvSignalements;
    @FXML private TableColumn<Signalement, String> colId;
    @FXML private TableColumn<Signalement, String> colCategorie;
    @FXML private TableColumn<Signalement, String> colLocalisation;
    @FXML private TableColumn<Signalement, String> colDate;
    @FXML private TableColumn<Signalement, String> colStatut;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final AuthService authService = new AuthService();
    private final SignalementService signalementService = new SignalementService();

    private Citoyen citoyen;         // le citoyen connecté (null si ce n'est pas un citoyen)
    private String cheminPhoto = null;

    /** Appelée automatiquement par JavaFX après le chargement du FXML. */
    @FXML
    public void initialize() {
        // Colonnes : on dit quoi afficher pour chaque Signalement
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colCategorie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategorie().getNom()));
        colLocalisation.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLocalisation()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateCreation().format(FORMAT)));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));

        // Citoyen connecté
        Utilisateur u = authService.getUtilisateurConnecte();
        if (u instanceof Citoyen) {
            citoyen = (Citoyen) u;
        } else {
            afficherMessage("Connectez-vous en tant que citoyen pour créer un signalement.", false);
        }

        // Catégories : à ajuster selon DepotService (voir remarque)
        cbCategorie.getItems().setAll(new DepotService().getTypesDechet());

        actualiserTableau();
    }

    @FXML
    private void onJoindrePhoto() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une photo");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File fichier = fc.showOpenDialog(lblPhoto.getScene().getWindow());
        if (fichier != null) {
            cheminPhoto = fichier.getAbsolutePath();
            lblPhoto.setText(fichier.getName());
        }
    }

    @FXML
    private void onEnvoyer() {
        try {
            Signalement s = signalementService.creerSignalement(citoyen, cbCategorie.getValue(),
                    tfLocalisation.getText(), taDescription.getText(), cheminPhoto);
            afficherMessage("Signalement n°" + s.getId() + " envoyé. Les agents ont été notifiés.", true);
            onEffacerChamps();
            actualiserTableau();
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), false);
        }
    }

    @FXML
    private void onEffacer() {
        onEffacerChamps();
        lblMessage.setText("");
    }

    @FXML
    private void onActualiser() {
        actualiserTableau();
    }

    @FXML
    private void onDeconnexion() {
        authService.deconnecter();
        try {
            Main.changerVue("view/connexion-view.fxml");
        } catch (IOException e) {
            afficherMessage("Impossible de revenir à l'écran de connexion.", false);
        }
    }

    private void onEffacerChamps() {
        cbCategorie.setValue(null);
        tfLocalisation.clear();
        taDescription.clear();
        cheminPhoto = null;
        lblPhoto.setText("Aucune photo");
    }

    private void actualiserTableau() {
        if (citoyen != null) {
            tvSignalements.getItems().setAll(signalementService.getSignalementsDuCitoyen(citoyen));
        }
    }

    private void afficherMessage(String message, boolean succes) {
        lblMessage.setStyle(succes ? "-fx-text-fill: green;" : "-fx-text-fill: red;");
        lblMessage.setText(message);
    }
}