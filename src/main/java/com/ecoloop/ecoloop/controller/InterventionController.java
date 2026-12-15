package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.model.*;
import com.ecoloop.ecoloop.service.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

/**
 * Contrôleur JavaFX : Espace Agent municipal — volet Interventions.
 * Vue associée : /com/ecoloop/ecoloop/view/intervention-view.fxml
 */
public class InterventionController {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String TOUS = "Tous";
    private static final String TOUTES = "Toutes";

    // ---------- Onglet 1 : signalements ----------
    @FXML private ComboBox<String> cbStatut;
    @FXML private ComboBox<String> cbCategorie;
    @FXML private TextField tfZone;
    @FXML private TableView<Signalement> tvSignalements;
    @FXML private TableColumn<Signalement, String> colId;
    @FXML private TableColumn<Signalement, String> colCategorie;
    @FXML private TableColumn<Signalement, String> colLocalisation;
    @FXML private TableColumn<Signalement, String> colDate;
    @FXML private TableColumn<Signalement, String> colStatut;
    @FXML private DatePicker dpDate;
    @FXML private TextField tfHeure;
    @FXML private TextField tfCommentaire;
    @FXML private Label lblMessage;

    // ---------- Onglet 2 : historique ----------
    @FXML private TableView<Intervention> tvHistorique;
    @FXML private TableColumn<Intervention, String> colHId;
    @FXML private TableColumn<Intervention, String> colHSignalement;
    @FXML private TableColumn<Intervention, String> colHPlanifiee;
    @FXML private TableColumn<Intervention, String> colHFin;
    @FXML private TableColumn<Intervention, String> colHStatut;
    @FXML private TableColumn<Intervention, String> colHCommentaire;

    private final AuthService authService = new AuthService();
    private final SignalementService signalementService = new SignalementService();
    private final InterventionService service = new InterventionService();
    private AgentMunicipal agent;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colCategorie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategorie().getNom()));
        colLocalisation.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLocalisation()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateCreation().format(FORMAT)));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));

        colHId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colHSignalement.setCellValueFactory(c -> new SimpleStringProperty("n°" + c.getValue().getSignalement().getId()
                + " - " + c.getValue().getSignalement().getLocalisation()));
        colHPlanifiee.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDatePlanifiee().format(FORMAT)));
        colHFin.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateFin() == null ? "-" : c.getValue().getDateFin().format(FORMAT)));
        colHStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));
        colHCommentaire.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCommentaire()));

        cbStatut.getItems().setAll(TOUS, Signalement.EN_ATTENTE, Signalement.PRIS_EN_CHARGE,
                Signalement.EN_COURS, Signalement.RESOLU, Signalement.REJETE);
        cbStatut.setValue(TOUS);

        cbCategorie.getItems().add(TOUTES);
        for (TypeDechet t : AdminService.getDepotServicePartage().getTypesDechet()) {
            cbCategorie.getItems().add(t.getNom());
        }
        cbCategorie.setValue(TOUTES);

        dpDate.setValue(LocalDate.now());
        tfHeure.setText("09:00");

        Utilisateur u = authService.getUtilisateurConnecte();
        if (u instanceof AgentMunicipal) {
            agent = (AgentMunicipal) u;
        } else {
            afficherMessage("Connectez-vous en tant qu'agent municipal.", true);
        }
        actualiser();
    }

    @FXML
    private void onFiltrer() {
        actualiser();
    }

    @FXML
    private void onReinitialiser() {
        cbStatut.setValue(TOUS);
        cbCategorie.setValue(TOUTES);
        tfZone.clear();
        actualiser();
    }

    @FXML
    private void onPrendreEnCharge() {
        try {
            Signalement s = selection();
            service.prendreEnCharge(s, agent, lireDateHeure());
            afficherMessage("Signalement n°" + s.getId() + " pris en charge.", false);
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), true);
        }
        actualiser();
    }

    @FXML
    private void onDemarrer() {
        try {
            Signalement s = selection();
            service.demarrer(s);
            afficherMessage("Intervention démarrée pour le signalement n°" + s.getId() + ".", false);
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), true);
        }
        actualiser();
    }

    @FXML
    private void onCloturer() {
        try {
            Signalement s = selection();
            int ep = service.cloturer(s, tfCommentaire.getText());
            tfCommentaire.clear();
            afficherMessage("Signalement n°" + s.getId() + " résolu : " + ep + " EP crédités au citoyen.", false);
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), true);
        }
        actualiser();
    }

    @FXML
    private void onRejeter() {
        try {
            Signalement s = selection();
            service.rejeter(s);
            afficherMessage("Signalement n°" + s.getId() + " rejeté.", false);
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), true);
        }
        actualiser();
    }

    @FXML
    private void onAnnulerIntervention() {
        try {
            Signalement s = selection();
            service.annuler(s);
            afficherMessage("Intervention annulée pour le signalement n°" + s.getId() + ".", false);
        } catch (IllegalArgumentException e) {
            afficherMessage(e.getMessage(), true);
        }
        actualiser();
    }

    // ---------- Méthodes utilitaires ----------

    private Signalement selection() {
        Signalement s = tvSignalements.getSelectionModel().getSelectedItem();
        if (s == null) {
            throw new IllegalArgumentException("Sélectionnez un signalement dans le tableau.");
        }
        return s;
    }

    private LocalDateTime lireDateHeure() {
        if (dpDate.getValue() == null) {
            throw new IllegalArgumentException("Choisissez une date de planification.");
        }
        if (dpDate.getValue().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La date de planification ne peut pas être dans le passé.");
        }
        try {
            return LocalDateTime.of(dpDate.getValue(), LocalTime.parse(tfHeure.getText().trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Heure invalide : écrivez par exemple 09:30.");
        }
    }

    private void actualiser() {
        String statut = TOUS.equals(cbStatut.getValue()) ? null : cbStatut.getValue();
        String categorie = TOUTES.equals(cbCategorie.getValue()) ? null : cbCategorie.getValue();
        tvSignalements.setItems(FXCollections.observableArrayList(
                service.filtrer(signalementService.getTousLesSignalements(), statut, categorie, tfZone.getText())));
        tvSignalements.refresh();
        tvHistorique.setItems(FXCollections.observableArrayList(service.getHistorique(agent)));
    }

    /** erreur = true : message rouge ; erreur = false : message vert. */
    private void afficherMessage(String message, boolean erreur) {
        lblMessage.setText(message);
        lblMessage.setStyle(erreur ? "-fx-text-fill: #C62828;" : "-fx-text-fill: #2E7D32;");
    }
}