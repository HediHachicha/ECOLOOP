package com.ecoloop.ecoloop.controller;


import com.ecoloop.ecoloop.model.*;
import com.ecoloop.ecoloop.service.*;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.function.Function;

/**
 * Contrôleur JavaFX : Espace Agent municipal — volet Dépôts.
 * Vue associée : /ecoloop/view/depot-view.fxml
 *
 * IMPORTANT : après FXMLLoader.load(), appeler init(...) (voir LISEZMOI.txt).
 */
public class DepotController {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ---------- Onglet 1 : nouveau dépôt ----------
    @FXML private TextField tfEmailCitoyen;
    @FXML private ComboBox<PointCollecte> cbPoint;
    @FXML private ComboBox<TypeDechet> cbType;
    @FXML private TextField tfPoids;
    @FXML private TableView<LigneDepot> tvLignes;
    @FXML private TableColumn<LigneDepot, String> colLigneType;
    @FXML private TableColumn<LigneDepot, String> colLignePoids;
    @FXML private TableColumn<LigneDepot, String> colLigneEp;
    @FXML private Label lblTotalEP;
    @FXML private Label lblMessage;

    // ---------- Onglet 2 : points de collecte ----------
    @FXML private TextField tfFiltreVille;
    @FXML private TableView<PointCollecte> tvPoints;
    @FXML private TableColumn<PointCollecte, String> colPointNom;
    @FXML private TableColumn<PointCollecte, String> colPointAdresse;
    @FXML private TableColumn<PointCollecte, String> colPointVille;
    @FXML private TableColumn<PointCollecte, String> colPointTypes;
    @FXML private TableColumn<PointCollecte, String> colPointEtat;

    // ---------- Onglet 3 : historique ----------
    @FXML private TableView<Depot> tvHistorique;
    @FXML private TableColumn<Depot, String> colHistDate;
    @FXML private TableColumn<Depot, String> colHistCitoyen;
    @FXML private TableColumn<Depot, String> colHistPoint;
    @FXML private TableColumn<Depot, String> colHistTotal;
    @FXML private TableColumn<Depot, String> colHistStatut;
    @FXML private TableColumn<Depot, String> colHistMotif;

    // ---------- Données ----------
    private DepotService service;
    private AgentMunicipal agent;
    private Function<String, Citoyen> rechercheCitoyen; // email -> Citoyen (ou null)
    private final ObservableList<LigneDepot> lignes = FXCollections.observableArrayList();

    /** Appelée automatiquement par JavaFX après le chargement du FXML. */
    @FXML
    private void initialize() {
        // Colonnes de l'onglet "Nouveau dépôt"
        colLigneType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType().getNom()));
        colLignePoids.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPoidsKg() + " kg"));
        colLigneEp.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getEpLigne())));
        tvLignes.setItems(lignes);

        // Colonnes de l'onglet "Points de collecte"
        colPointNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colPointAdresse.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdresse()));
        colPointVille.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVille()));
        colPointTypes.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTypesAcceptesTexte()));
        colPointEtat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActif() ? "Actif" : "Inactif"));

        // Colonnes de l'onglet "Historique"
        colHistDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateDepot().format(FORMAT_DATE)));
        colHistCitoyen.setCellValueFactory(c -> {
            Citoyen cit = c.getValue().getCitoyen();
            return new SimpleStringProperty(cit == null ? "-" : cit.getPrenom() + " " + cit.getNom());
        });
        colHistPoint.setCellValueFactory(c -> {
            PointCollecte p = c.getValue().getPointCollecte();
            return new SimpleStringProperty(p == null ? "-" : p.getNom());
        });
        colHistTotal.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTotalEP() + " EP"));
        colHistStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));
        colHistMotif.setCellValueFactory(c -> {
            String motif = c.getValue().getMotifRefus();
            return new SimpleStringProperty(motif == null ? "" : motif);
        });

        mettreAJourTotal();
        // Chargement automatique par défaut si init(...) n'est pas appelé par le parent
        AuthService authService = new AuthService();
        Utilisateur connecte = authService.getUtilisateurConnecte();
        AgentMunicipal agentConnecte = (connecte instanceof AgentMunicipal) ? (AgentMunicipal) connecte : null;

        init(AdminService.getDepotServicePartage(), agentConnecte, email -> {
            for (Utilisateur u : authService.getUtilisateurs()) {
                if (u instanceof Citoyen && u.getEmail().equalsIgnoreCase(email.trim())) {
                    return (Citoyen) u;
                }
            }
            return null;
        });
    }

    /**
     * À appeler juste après FXMLLoader.load().
     * @param service           le DepotService partagé de l'application
     * @param agent             l'agent municipal connecté
     * @param rechercheCitoyen  fonction qui retrouve un citoyen à partir de son e-mail (AuthService de Fourat)
     */
    public void init(DepotService service, AgentMunicipal agent, Function<String, Citoyen> rechercheCitoyen) {
        this.service = service;
        this.agent = agent;
        this.rechercheCitoyen = rechercheCitoyen;

        cbPoint.setItems(FXCollections.observableArrayList(service.getPointsActifs()));
        cbType.setItems(FXCollections.observableArrayList(service.getTypesDechet()));
        onActualiserPoints();
        onActualiserHistorique();
        afficherMessage("Prêt. Saisissez l'e-mail du citoyen puis ajoutez des lignes.", false);
    }

    // ------------------------------------------------------------------
    //  Actions de l'onglet "Nouveau dépôt"
    // ------------------------------------------------------------------

    @FXML
    private void onAjouterLigne() {
        TypeDechet type = cbType.getValue();
        if (type == null) {
            afficherMessage("Choisissez un type de déchet.", true);
            return;
        }
        double poids;
        try {
            poids = Double.parseDouble(tfPoids.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            afficherMessage("Poids invalide : entrez un nombre (ex. 2.5).", true);
            return;
        }
        if (poids <= 0) {
            afficherMessage("Le poids doit être strictement positif.", true);
            return;
        }
        if (poids > Depot.POIDS_MAX_PAR_LIGNE_KG) {
            afficherMessage("Poids trop élevé (maximum " + Depot.POIDS_MAX_PAR_LIGNE_KG + " kg par ligne).", true);
            return;
        }
        lignes.add(new LigneDepot(lignes.size() + 1, type, poids));
        tfPoids.clear();
        mettreAJourTotal();
        afficherMessage("Ligne ajoutée.", false);
    }

    @FXML
    private void onSupprimerLigne() {
        LigneDepot selection = tvLignes.getSelectionModel().getSelectedItem();
        if (selection == null) {
            afficherMessage("Sélectionnez une ligne à supprimer.", true);
            return;
        }
        lignes.remove(selection);
        mettreAJourTotal();
    }

    @FXML
    private void onValiderDepot() {
        if (service == null) {
            afficherMessage("Écran non initialisé (init non appelé).", true);
            return;
        }
        String email = tfEmailCitoyen.getText() == null ? "" : tfEmailCitoyen.getText().trim();
        if (email.isEmpty()) {
            afficherMessage("Saisissez l'e-mail du citoyen.", true);
            return;
        }
        Citoyen citoyen = (rechercheCitoyen == null) ? null : rechercheCitoyen.apply(email);
        if (citoyen == null) {
            afficherMessage("Aucun citoyen trouvé avec cet e-mail.", true);
            return;
        }
        PointCollecte point = cbPoint.getValue();
        if (point == null) {
            afficherMessage("Choisissez un point de collecte.", true);
            return;
        }
        if (lignes.isEmpty()) {
            afficherMessage("Ajoutez au moins une ligne au dépôt.", true);
            return;
        }

        Depot depot = service.enregistrerDepot(citoyen, agent, point, new ArrayList<>(lignes));

        if (Depot.STATUT_VALIDE.equals(depot.getStatut())) {
            afficherMessage("Dépôt validé : +" + depot.getTotalEP() + " EP crédités à "
                    + citoyen.getPrenom() + " " + citoyen.getNom() + ".", false);
        } else {
            afficherMessage("Dépôt refusé : " + depot.getMotifRefus(), true);
        }
        lignes.clear();
        mettreAJourTotal();
        onActualiserHistorique();
    }

    @FXML
    private void onAnnuler() {
        lignes.clear();
        tfPoids.clear();
        tfEmailCitoyen.clear();
        cbPoint.getSelectionModel().clearSelection();
        cbType.getSelectionModel().clearSelection();
        mettreAJourTotal();
        afficherMessage("Saisie annulée.", false);
    }

    // ------------------------------------------------------------------
    //  Onglets "Points de collecte" et "Historique"
    // ------------------------------------------------------------------

    @FXML
    private void onActualiserPoints() {
        if (service == null) {
            return;
        }
        String ville = (tfFiltreVille == null) ? "" : tfFiltreVille.getText();
        tvPoints.setItems(FXCollections.observableArrayList(service.rechercherPointsParVille(ville)));
    }

    @FXML
    private void onActualiserHistorique() {
        if (service == null) {
            return;
        }
        tvHistorique.setItems(FXCollections.observableArrayList(service.getDepotsDeAgent(agent)));
    }

    // ------------------------------------------------------------------
    //  Utilitaires
    // ------------------------------------------------------------------

    private void mettreAJourTotal() {
        int total = 0;
        for (LigneDepot l : lignes) {
            total += l.getEpLigne();
        }
        lblTotalEP.setText("Total estimé : " + total + " EP");
    }

    private void afficherMessage(String texte, boolean erreur) {
        lblMessage.setText(texte);
        lblMessage.setStyle(erreur ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #1e7b3a;");
    }
}
