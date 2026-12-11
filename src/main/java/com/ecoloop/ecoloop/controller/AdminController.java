package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.Main;
import com.ecoloop.ecoloop.model.*;
import com.ecoloop.ecoloop.service.*;
import javafx.beans.property.SimpleDoubleProperty;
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
    private final ObservableList<TypeDechet> categoriesObs = FXCollections.observableArrayList();
    private final ObservableList<PointCollecte> pointsObs = FXCollections.observableArrayList();

    // Onglet Utilisateurs
    @FXML private TextField txtNomAgent, txtPrenomAgent, txtEmailAgent, txtTelephoneAgent;
    @FXML private TextField txtMatriculeAgent, txtDepartementAgent, txtZoneAgent;
    @FXML private PasswordField txtMdpAgent;
    @FXML private TableView<Utilisateur> tableUtilisateurs;

    // Onglet Catégories & Barèmes EP
    @FXML private TextField txtNomCategorie, txtTauxEP;
    @FXML private TableView<TypeDechet> tableCategories;

    // Onglet Points de collecte
    @FXML private TextField txtNomPoint, txtAdressePoint, txtVillePoint;
    @FXML private ComboBox<TypeDechet> cbTypePourPoint;
    @FXML private TableView<PointCollecte> tablePointsCollecte;

    // Onglet Récompenses (en attente de Recompense.java)
    @FXML private TextField txtNomRecompense, txtDescRecompense, txtCoutEP, txtStockRecompense;
    @FXML private TableView<?> tableRecompenses;

    // Onglet Statistiques
    @FXML private Label lblStatUtilisateurs, lblStatPointsEtTypes, lblStatSignalements, lblStatDepots, lblStatEP;

    @FXML
    public void initialize() {
        chargerUtilisateursTestSiVide();

        configurerTableUtilisateurs();
        configurerTableCategories();
        configurerTablePointsCollecte();

        rafraichirUtilisateurs();
        rafraichirCategories();
        rafraichirPointsCollecte();
        handleActualiserStats();
    }

    private void chargerUtilisateursTestSiVide() {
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
    // ==================== CONFIGURATION DES TABLEAUX ==================== //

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

    private void configurerTableCategories() {
        TableColumn<TypeDechet, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()));
        colId.setPrefWidth(60);

        TableColumn<TypeDechet, String> colNom = new TableColumn<>("Catégorie de déchet");
        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        colNom.setPrefWidth(260);

        TableColumn<TypeDechet, Number> colTaux = new TableColumn<>("Barème (EP / kg)");
        colTaux.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getTauxEpParKg()));
        colTaux.setPrefWidth(160);

        tableCategories.getColumns().setAll(colId, colNom, colTaux);
        tableCategories.setItems(categoriesObs);

        // Pré-remplissage automatique à la sélection d'une ligne
        tableCategories.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtNomCategorie.setText(newVal.getNom());
                txtTauxEP.setText(String.valueOf(newVal.getTauxEpParKg()));
            }
        });
    }

    private void configurerTablePointsCollecte() {
        TableColumn<PointCollecte, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()));
        colId.setPrefWidth(50);

        TableColumn<PointCollecte, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        colNom.setPrefWidth(190);

        TableColumn<PointCollecte, String> colAdresse = new TableColumn<>("Adresse");
        colAdresse.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAdresse()));
        colAdresse.setPrefWidth(180);

        TableColumn<PointCollecte, String> colVille = new TableColumn<>("Ville");
        colVille.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVille()));
        colVille.setPrefWidth(110);

        TableColumn<PointCollecte, String> colTypes = new TableColumn<>("Types acceptés");
        colTypes.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTypesAcceptesTexte()));
        colTypes.setPrefWidth(220);

        TableColumn<PointCollecte, String> colEtat = new TableColumn<>("État");
        colEtat.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isActif() ? "Actif" : "Inactif"));
        colEtat.setPrefWidth(80);

        tablePointsCollecte.getColumns().setAll(colId, colNom, colAdresse, colVille, colTypes, colEtat);
        tablePointsCollecte.setItems(pointsObs);

        // Pré-remplissage automatique à la sélection d'une ligne
        tablePointsCollecte.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtNomPoint.setText(newVal.getNom());
                txtAdressePoint.setText(newVal.getAdresse());
                txtVillePoint.setText(newVal.getVille());
            }
        });
    }
// ==================== RAFRAÎCHISSEMENT ====================

    private void rafraichirUtilisateurs() {
        utilisateursObs.setAll(adminService.getTousLesUtilisateurs());
        tableUtilisateurs.refresh();
    }

    private void rafraichirCategories() {
        categoriesObs.setAll(adminService.getTousLesTypesDechet());
        tableCategories.refresh();
        cbTypePourPoint.setItems(FXCollections.observableArrayList(adminService.getTousLesTypesDechet()));
    }

    private void rafraichirPointsCollecte() {
        pointsObs.setAll(adminService.getTousLesPointsCollecte());
        tablePointsCollecte.refresh();
    }
// ==================== ACTIONS : UTILISATEURS ====================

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

    // ==================== ACTIONS : CATÉGORIES & BARÈMES EP ==================== //

    @FXML
    private void handleAjouterCategorie() {
        if (txtNomCategorie.getText().isBlank() || txtTauxEP.getText().isBlank()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs manquants",
                    "Veuillez saisir le nom de la catégorie et le taux EP/kg.");
            return;
        }
        double taux;
        try {
            taux = Double.parseDouble(txtTauxEP.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.WARNING, "Format invalide",
                    "Le taux EP doit être un nombre (ex: 10 ou 7.5).");
            return;
        }
        if (taux <= 0) {
            afficherAlerte(Alert.AlertType.WARNING, "Valeur invalide",
                    "Le taux EP/kg doit être strictement positif.");
            return;
        }

        TypeDechet cree = adminService.ajouterTypeDechet(txtNomCategorie.getText(), taux);
        if (cree == null) {
            afficherAlerte(Alert.AlertType.ERROR, "Ajout impossible",
                    "Une catégorie portant ce nom existe déjà.");
            return;
        }

        txtNomCategorie.clear();
        txtTauxEP.clear();
        rafraichirCategories();
        handleActualiserStats();
    }

    @FXML
    private void handleModifierBareme() {
        TypeDechet selectionne = tableCategories.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Sélectionnez une catégorie dans le tableau pour modifier son barème.");
            return;
        }
        double nouveauTaux;
        try {
            nouveauTaux = Double.parseDouble(txtTauxEP.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            afficherAlerte(Alert.AlertType.WARNING, "Format invalide",
                    "Le taux EP doit être un nombre positif.");
            return;
        }
        if (!adminService.modifierBaremeEP(selectionne, nouveauTaux)) {
            afficherAlerte(Alert.AlertType.WARNING, "Valeur invalide",
                    "Le nouveau taux EP/kg doit être strictement positif.");
            return;
        }
        rafraichirCategories();
        afficherAlerte(Alert.AlertType.INFORMATION, "Barème mis à jour",
                selectionne.getNom() + " : " + nouveauTaux + " EP/kg.");
    }

    @FXML
    private void handleSupprimerCategorie() {
        TypeDechet selectionne = tableCategories.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner une catégorie à supprimer.");
            return;
        }
        adminService.supprimerTypeDechet(selectionne.getId());
        txtNomCategorie.clear();
        txtTauxEP.clear();
        rafraichirCategories();
        handleActualiserStats();
    }

    // ==================== ACTIONS : POINTS DE COLLECTE ==================== //

    @FXML
    private void handleAjouterPoint() {
        if (txtNomPoint.getText().isBlank() || txtAdressePoint.getText().isBlank()
                || txtVillePoint.getText().isBlank()) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs manquants",
                    "Veuillez remplir le nom, l'adresse et la ville du point de collecte.");
            return;
        }
        adminService.ajouterPointCollecte(
                txtNomPoint.getText(), txtAdressePoint.getText(), txtVillePoint.getText()
        );
        viderFormulairePoint();
        rafraichirPointsCollecte();
        handleActualiserStats();
    }

    @FXML
    private void handleModifierPoint() {
        PointCollecte selectionne = tablePointsCollecte.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Sélectionnez un point de collecte dans le tableau pour le modifier.");
            return;
        }
        boolean ok = adminService.modifierPointCollecte(
                selectionne, txtNomPoint.getText(), txtAdressePoint.getText(), txtVillePoint.getText()
        );
        if (!ok) {
            afficherAlerte(Alert.AlertType.WARNING, "Champs manquants",
                    "Le nom, l'adresse et la ville ne peuvent pas être vides.");
            return;
        }
        rafraichirPointsCollecte();
    }

    @FXML
    private void handleAssocierTypeAuPoint() {
        PointCollecte point = tablePointsCollecte.getSelectionModel().getSelectedItem();
        TypeDechet type = cbTypePourPoint.getValue();
        if (point == null || type == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Sélection incomplète",
                    "Sélectionnez un point dans le tableau et choisissez un type de déchet.");
            return;
        }
        adminService.associerTypeAuPoint(point, type);
        rafraichirPointsCollecte();
    }

    @FXML
    private void handleToggleActifPoint() {
        PointCollecte selectionne = tablePointsCollecte.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner un point de collecte.");
            return;
        }
        adminService.activerDesactiverPointCollecte(selectionne);
        rafraichirPointsCollecte();
        handleActualiserStats();
    }

    @FXML
    private void handleSupprimerPoint() {
        PointCollecte selectionne = tablePointsCollecte.getSelectionModel().getSelectedItem();
        if (selectionne == null) {
            afficherAlerte(Alert.AlertType.WARNING, "Aucune sélection",
                    "Veuillez sélectionner un point de collecte à supprimer.");
            return;
        }
        adminService.supprimerPointCollecte(selectionne.getId());
        viderFormulairePoint();
        rafraichirPointsCollecte();
        handleActualiserStats();
    }

    // ==================== ACTIONS : STATISTIQUES ==================== //

    @FXML
    private void handleActualiserStats() {
        lblStatUtilisateurs.setText(String.format(
                "Total utilisateurs : %d  (Citoyens : %d | Agents : %d)",
                adminService.getNombreTotalUtilisateurs(),
                adminService.getNombreCitoyens(),
                adminService.getNombreAgents()
        ));
        lblStatPointsEtTypes.setText(String.format(
                "Points de collecte actifs : %d  |  Catégories de déchets : %d",
                adminService.getNombrePointsCollecteActifs(),
                adminService.getNombreTypesDechet()
        ));
        lblStatSignalements.setText("Signalements résolus : " + adminService.getNombreSignalementsResolus());
        lblStatDepots.setText("Dépôts validés : " + adminService.getNombreDepotsValides());
        lblStatEP.setText("Eco Points distribués : " + adminService.getTotalEPDistribues());
    }

    // ==================== EN ATTENTE (RÉCOMPENSES & LOGIN) ==================== //

    @FXML private void handleAjouterRecompense() { /* TODO après push de Mariem Amri */ }
    @FXML private void handleMajStock() { /* TODO après push de Mariem Amri */ }
    @FXML private void handleSupprimerRecompense() { /* TODO après push de Mariem Amri */ }

    @FXML
    private void handleDeconnexion() {
        new AuthService().deconnecter();
        // TODO (après push de Fourat) : Main.changerVue("view/login.fxml");
        afficherAlerte(Alert.AlertType.INFORMATION, "Déconnexion",
                "Session fermée (redirection vers login.fxml à activer dès qu'elle sera disponible).");
    }

    // ==================== UTILITAIRES ==================== //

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

    private void viderFormulairePoint() {
        txtNomPoint.clear();
        txtAdressePoint.clear();
        txtVillePoint.clear();
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}