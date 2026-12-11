package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import com.ecoloop.ecoloop.model.*;
import com.ecoloop.ecoloop.service.*;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.LocalDate;

public class AdminController {

    private final AdminService adminService = new AdminService();
    private final ObservableList<Utilisateur> utilisateursObs = FXCollections.observableArrayList();

    // Onglet Utilisateurs
    @FXML private TextField txtNomAgent, txtPrenomAgent, txtEmailAgent, txtTelephoneAgent;
    @FXML private TextField txtMatriculeAgent, txtDepartementAgent, txtZoneAgent;
    @FXML private PasswordField txtMdpAgent;
    @FXML private TableView<Utilisateur> tableUtilisateurs;

    // Onglet Catégories & Barèmes EP
    @FXML private TextField txtNomCategorie, txtTauxEP;
    @FXML private TableView<?> tableCategories;

    // Onglet Points de collecte
    @FXML private TextField txtNomPoint, txtAdressePoint, txtVillePoint;
    @FXML private TableView<?> tablePointsCollecte;

    // Onglet Récompenses
    @FXML private TextField txtNomRecompense, txtDescRecompense, txtCoutEP, txtStockRecompense;
    @FXML private TableView<?> tableRecompenses;

    // Onglet Statistiques
    @FXML private Label lblStatUtilisateurs, lblStatSignalements, lblStatDepots, lblStatEP;

    @FXML
    public void initialize() {
        chargerDonneesTestSiVide();
        configurerTableUtilisateurs();
        rafraichirUtilisateurs();
        handleActualiserStats();
    }

    private void chargerDonneesTestSiVide() {
        AuthService authService = new AuthService();
        if (authService.getUtilisateurs().isEmpty()) {
            authService.ajouterUtilisateur(new Administrateur(
                    0, "Hachicha", "Hedi", "admin@ecoloop.tn", "admin123",
                    "20111222", "ADM-01", "Direction", LocalDate.now(), "Administrateur principal"
            ));
            authService.ajouterUtilisateur(new Citoyen(
                    0, "Ben Ali", "Sami", "sami@ecoloop.tn", "1234",
                    "55444333", "Rue Habib Bourguiba", "Centre-ville"
            ));
        }
    }

    private void configurerTableUtilisateurs() {
        TableColumn<Utilisateur, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()));
        colId.setPrefWidth(50);

        TableColumn<Utilisateur, String> colNom = new TableColumn<>("Nom complet");
        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNomComplet()));
        colNom.setPrefWidth(180);

        TableColumn<Utilisateur, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));
        colEmail.setPrefWidth(200);

        TableColumn<Utilisateur, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTelephone()));
        colTel.setPrefWidth(120);

        TableColumn<Utilisateur, String> colRole = new TableColumn<>("Rôle");
        colRole.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRole()));
        colRole.setPrefWidth(100);

        TableColumn<Utilisateur, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatut()));
        colStatut.setPrefWidth(110);

        tableUtilisateurs.getColumns().setAll(colId, colNom, colEmail, colTel, colRole, colStatut);
        tableUtilisateurs.setItems(utilisateursObs);
    }

    private void rafraichirUtilisateurs() {
        utilisateursObs.setAll(adminService.getTousLesUtilisateurs());
        tableUtilisateurs.refresh();
    }

    @FXML
    private void handleAjouterAgent() {
        if (txtNomAgent.getText().isBlank() || txtPrenomAgent.getText().isBlank()
                || txtEmailAgent.getText().isBlank() || txtMdpAgent.getText().isBlank()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs manquants",
                    "Veuillez remplir au minimum le nom, le prénom, l'email et le mot de passe.");
            return;
        }

        AgentMunicipal cree = adminService.ajouterAgentMunicipal(
                txtNomAgent.getText(),
                txtPrenomAgent.getText(),
                txtEmailAgent.getText(),
                txtMdpAgent.getText(),
                txtTelephoneAgent.getText(),
                txtMatriculeAgent.getText(),
                txtDepartementAgent.getText(),
                txtZoneAgent.getText()
        );

        if (cree == null) {
            afficherAlerte(Alert.AlertType.ERROR, "Ajout impossible",
                    "Cet email est déjà utilisé par un autre compte.");
            return;
        }

        viderFormulaireAgent();
        rafraichirUtilisateurs();
        handleActualiserStats();
        afficherAlerte(Alert.AlertType.INFORMATION, "Succès",
                "Agent municipal ajouté : " + cree.getNomComplet());
    }

    @FXML
    private void handleToggleActifUtilisateur() {
        Utilisateur selectionne = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner un utilisateur dans le tableau.");
            return;
        }
        adminService.activerDesactiverCompte(selectionne, !selectionne.isActif());
        rafraichirUtilisateurs();
    }

    @FXML
    private void handleSupprimerUtilisateur() {
        Utilisateur selectionne = tableUtilisateurs.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner un utilisateur à supprimer.");
            return;
        }
        boolean supprime = adminService.supprimerUtilisateur(selectionne.getId());
        if (!supprime) {
            afficherAlerte(Alert.AlertType.ERROR, "Suppression impossible",
                    "Vous ne pouvez pas supprimer le compte actuellement connecté.");
            return;
        }
        rafraichirUtilisateurs();
        handleActualiserStats();
    }

    @FXML
    private void handleActualiserStats() {
        lblStatUtilisateurs.setText(String.format(
                "Total utilisateurs : %d  (Citoyens : %d | Agents : %d)",
                adminService.getNombreTotalUtilisateurs(),
                adminService.getNombreCitoyens(),
                adminService.getNombreAgents()
        ));
        lblStatSignalements.setText("Signalements résolus : " + adminService.getNombreSignalementsResolus());
        lblStatDepots.setText("Dépôts validés : " + adminService.getNombreDepotsValides());
        lblStatEP.setText("Eco Points distribués : " + adminService.getTotalEPDistribues());
    }

    // ==================== EN ATTENTE DES AUTRES MODÈLES ====================

    @FXML
    private void handleAjouterCategorie() {
        try {
            double taux = Double.parseDouble(txtTauxEP.getText());
            if (taux <= 0 || txtNomCategorie.getText().isBlank()) {
                afficherAlerte(Alert.AlertType.WARNING, "Saisie invalide", "Indiquez un nom et un taux positif.");
                return;
            }
            // TODO (après push de Nouhene) : adminService.ajouterTypeDechet(...)
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.WARNING, "Format invalide", "Le taux EP doit être un nombre.");
        }
    }

    @FXML private void handleModifierBareme() { /* TODO après push de Nouhene */ }
    @FXML private void handleSupprimerCategorie() { /* TODO après push de Nouhene */ }
    @FXML private void handleAjouterPoint() { /* TODO après push de Nouhene */ }
    @FXML private void handleSupprimerPoint() { /* TODO après push de Nouhene */ }
    @FXML private void handleAjouterRecompense() { /* TODO après push de Mariem Amri */ }
    @FXML private void handleMajStock() { /* TODO après push de Mariem Amri */ }
    @FXML private void handleSupprimerRecompense() { /* TODO après push de Mariem Amri */ }

    @FXML
    private void handleDeconnexion() throws IOException {
        new AuthService().deconnecter();
        // TODO (après push de Fourat) : Main.changerVue("view/login.fxml");
        afficherAlerte(Alert.AlertType.INFORMATION, "Déconnexion",
                "Session fermée (redirection vers login.fxml à activer dès qu'elle sera disponible).");
    }

    private void viderFormulaireAgent() {
        txtNomAgent.clear();
        txtPrenomAgent.clear();
        txtEmailAgent.clear();
        txtMdpAgent.clear();
        txtTelephoneAgent.clear();
        txtMatriculeAgent.clear();
        txtDepartementAgent.clear();
        txtZoneAgent.clear();
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}