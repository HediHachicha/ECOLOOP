package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Echange;
import com.ecoloop.ecoloop.model.Recompense;
import com.ecoloop.ecoloop.model.TransactionEP;
import com.ecoloop.ecoloop.service.RecompenseService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;
import java.util.function.Function;

/**
 * Contrôleur JavaFX : Espace Citoyen — volet Récompenses (catalogue, échange, solde, historique).
 * Vue associée : /com/ecoloop/ecoloop/view/recompense-view.fxml
 *
 * IMPORTANT : après FXMLLoader.load(), appeler init(citoyen) :
 *     RecompenseController c = loader.getController();
 *     c.init((Citoyen) utilisateurConnecte);
 */
public class RecompenseController {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private Label lblSolde;
    @FXML private Label lblMessage;

    @FXML private TableView<Recompense> tvCatalogue;
    @FXML private TableColumn<Recompense, String> colRecNom;
    @FXML private TableColumn<Recompense, String> colRecDescription;
    @FXML private TableColumn<Recompense, String> colRecCout;
    @FXML private TableColumn<Recompense, String> colRecStock;

    @FXML private TableView<TransactionEP> tvHistorique;
    @FXML private TableColumn<TransactionEP, String> colTrDate;
    @FXML private TableColumn<TransactionEP, String> colTrType;
    @FXML private TableColumn<TransactionEP, String> colTrMontant;
    @FXML private TableColumn<TransactionEP, String> colTrDescription;
    @FXML private TableColumn<TransactionEP, String> colTrSolde;

    private final RecompenseService service = new RecompenseService();
    private Citoyen citoyen;

    @FXML
    public void initialize() {
        colonne(colRecNom, Recompense::getNom);
        colonne(colRecDescription, Recompense::getDescription);
        colonne(colRecCout, r -> String.valueOf(r.getCoutEP()));
        colonne(colRecStock, r -> r.getStock() > 0 ? String.valueOf(r.getStock()) : "Rupture");

        colonne(colTrDate, t -> t.getDate().format(FORMAT_DATE));
        colonne(colTrType, t -> TransactionEP.TYPE_CREDIT.equals(t.getType()) ? "Crédit" : "Débit");
        colonne(colTrMontant, t -> (TransactionEP.TYPE_CREDIT.equals(t.getType()) ? "+" : "-") + t.getMontant());
        colonne(colTrDescription, TransactionEP::getDescription);
        colonne(colTrSolde, t -> String.valueOf(t.getSoldeApres()));
        com.ecoloop.ecoloop.model.Utilisateur u = new com.ecoloop.ecoloop.service.AuthService().getUtilisateurConnecte();
        if (u instanceof Citoyen) {
            init((Citoyen) u);
        }
    }

    /** À appeler juste après FXMLLoader.load(). */
    public void init(Citoyen citoyen) {
        this.citoyen = citoyen;
        rafraichir();
    }

    @FXML
    public void handleEchanger() {
        masquerMessage();
        Recompense choisie = tvCatalogue.getSelectionModel().getSelectedItem();
        if (choisie == null) {
            afficherMessage("Sélectionnez d'abord une récompense.", true);
            return;
        }
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Échanger " + choisie.getCoutEP() + " EP contre « " + choisie.getNom() + " » ?",
                ButtonType.YES, ButtonType.NO);
        confirmation.setHeaderText("Confirmer l'échange");
        if (confirmation.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }
        Echange echange = service.demanderEchange(citoyen, choisie);
        if (Echange.STATUT_VALIDE.equals(echange.getStatut())) {
            afficherMessage("Échange validé ! Nouveau solde : " + service.getSolde(citoyen) + " EP.", false);
        } else {
            afficherMessage(echange.getMotifRefus(), true);
        }
        rafraichir();
    }

    @FXML
    public void handleActualiser() {
        rafraichir();
    }

    private void rafraichir() {
        if (citoyen == null) {
            return;
        }
        lblSolde.setText("Solde : " + service.getSolde(citoyen) + " EP");
        tvCatalogue.setItems(FXCollections.observableArrayList(service.getCatalogue()));
        tvHistorique.setItems(FXCollections.observableArrayList(service.getHistoriqueTransactions(citoyen)));
    }

    private <T> void colonne(TableColumn<T, String> col, Function<T, String> extracteur) {
        col.setCellValueFactory(cell -> new SimpleStringProperty(extracteur.apply(cell.getValue())));
    }

    private void afficherMessage(String texte, boolean erreur) {
        lblMessage.setText(texte);
        lblMessage.setStyle(erreur ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #2e7d32;");
    }

    private void masquerMessage() {
        lblMessage.setText("");
    }
}
