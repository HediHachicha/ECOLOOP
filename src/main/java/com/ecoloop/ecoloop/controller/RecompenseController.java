
package com.ecoloop.ecoloop.controller;

import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Echange;
import com.ecoloop.ecoloop.model.Recompense;
import com.ecoloop.ecoloop.model.TransactionEP;
import com.ecoloop.ecoloop.service.RecompenseService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/** Catalogue visuel des récompenses et historique des transactions. */
public class RecompenseController {

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final String IMAGE_BASE =
            "/com/ecoloop/ecoloop/images/rewards/";

    private static final Map<String, String> IMAGES = new HashMap<>();

    static {
        IMAGES.put("Sac réutilisable ECOLOOP", "sac-reutilisable.png");
        IMAGES.put("Gourde inox", "gourde-reutilisable.png");
        IMAGES.put("Sacs poubelle biodégradables", "sacs-poubelle-biodegradables.png");
        IMAGES.put("Liquide vaisselle écologique", "liquide-vaisselle.png");
        IMAGES.put("Lessive écologique", "lessive-ecologique.png");
        IMAGES.put("Kit de nettoyage écologique", "kit-nettoyage-ecologique.png");
    }

    @FXML private Label lblSolde;
    @FXML private Label lblMessage;
    @FXML private FlowPane catalogueCards;
    @FXML private Button btnEchanger;

    @FXML private TableView<TransactionEP> tvHistorique;
    @FXML private TableColumn<TransactionEP, String> colTrDate;
    @FXML private TableColumn<TransactionEP, String> colTrType;
    @FXML private TableColumn<TransactionEP, String> colTrMontant;
    @FXML private TableColumn<TransactionEP, String> colTrDescription;
    @FXML private TableColumn<TransactionEP, String> colTrSolde;

    private final RecompenseService service = new RecompenseService();

    private Citoyen citoyen;
    private Recompense recompenseSelectionnee;

    @FXML
    public void initialize() {
        colonne(colTrDate, t -> t.getDate().format(FORMAT_DATE));

        colonne(colTrType, t ->
                TransactionEP.TYPE_CREDIT.equals(t.getType())
                        ? "Crédit" : "Débit");

        colonne(colTrMontant, t ->
                (TransactionEP.TYPE_CREDIT.equals(t.getType())
                        ? "+" : "-") + t.getMontant());

        colonne(colTrDescription, TransactionEP::getDescription);

        colonne(colTrSolde, t ->
                String.valueOf(t.getSoldeApres()));

        btnEchanger.setDisable(true);

        com.ecoloop.ecoloop.model.Utilisateur u =
                new com.ecoloop.ecoloop.service.AuthService()
                        .getUtilisateurConnecte();

        if (u instanceof Citoyen) {
            init((Citoyen) u);
        }
    }

    /** À appeler juste après FXMLLoader.load() si le citoyen n'est pas déjà connecté. */
    public void init(Citoyen citoyen) {
        this.citoyen = citoyen;
        rafraichir();
    }

    @FXML
    public void handleEchanger() {
        masquerMessage();

        Recompense choisie = recompenseSelectionnee;

        if (choisie == null) {
            afficherMessage(
                    "Sélectionnez d'abord une récompense.", true);
            return;
        }

        if (!choisie.isDisponible()) {
            afficherMessage(
                    "Cette récompense n'est plus disponible.", true);
            rafraichir();
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Échanger " + choisie.getCoutEP()
                        + " EP contre « " + choisie.getNom() + " » ?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirmation.setHeaderText("Confirmer l'échange");

        if (confirmation.showAndWait()
                .orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        Echange echange =
                service.demanderEchange(citoyen, choisie);

        if (Echange.STATUT_VALIDE.equals(echange.getStatut())) {
            afficherMessage(
                    "Échange validé ! Nouveau solde : "
                            + service.getSolde(citoyen) + " EP.",
                    false
            );
        } else {
            afficherMessage(echange.getMotifRefus(), true);
        }

        recompenseSelectionnee = null;
        btnEchanger.setDisable(true);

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

        lblSolde.setText(
                "Solde : " + service.getSolde(citoyen) + " EP");

        afficherCatalogue();

        tvHistorique.setItems(
                FXCollections.observableArrayList(
                        service.getHistoriqueTransactions(citoyen)));
    }

    private void afficherCatalogue() {
        catalogueCards.getChildren().clear();

        for (Recompense recompense : service.getCatalogue()) {
            catalogueCards.getChildren().add(
                    creerCarte(recompense));
        }
    }

    private VBox creerCarte(Recompense recompense) {
        VBox carte = new VBox(9);

        carte.setAlignment(Pos.TOP_CENTER);
        carte.setPrefWidth(225);
        carte.setMinHeight(300);

        carte.getStyleClass().add("reward-card");

        String fichier =
                IMAGES.getOrDefault(recompense.getNom(), "");

        if (!fichier.isBlank()) {
            var url = getClass().getResource(IMAGE_BASE + fichier);

            if (url != null) {
                ImageView photo = new ImageView(
                        new Image(
                                url.toExternalForm(),
                                190,
                                145,
                                true,
                                true
                        )
                );

                photo.setFitWidth(190);
                photo.setFitHeight(145);
                photo.setPreserveRatio(true);

                photo.getStyleClass().add("reward-image");

                carte.getChildren().add(photo);
            }
        } else {
            Label illustration = new Label("🎁");

            illustration.getStyleClass()
                    .add("reward-placeholder");

            carte.getChildren().add(illustration);
        }

        Label nom = new Label(recompense.getNom());
        nom.getStyleClass().add("reward-name");
        nom.setWrapText(true);

        Label description =
                new Label(recompense.getDescription());

        description.getStyleClass()
                .add("reward-description");

        description.setWrapText(true);

        Label prix =
                new Label(recompense.getCoutEP() + " EP");

        prix.getStyleClass().add("reward-price");

        Label stock = new Label(
                recompense.getStock() > 0
                        ? "En stock : " + recompense.getStock()
                        : "Rupture de stock"
        );

        stock.getStyleClass().add(
                recompense.getStock() > 0
                        ? "reward-stock"
                        : "reward-out-of-stock"
        );

        carte.getChildren().addAll(
                nom,
                description,
                prix,
                stock
        );

        if (!recompense.isDisponible()) {
            carte.getStyleClass().add("reward-unavailable");
        }

        if (recompense == recompenseSelectionnee) {
            carte.getStyleClass().add("reward-selected");
        }

        carte.setOnMouseClicked(event -> {
            if (!recompense.isDisponible()) {
                return;
            }

            recompenseSelectionnee = recompense;
            btnEchanger.setDisable(false);

            afficherCatalogue();

            lblMessage.setText(
                    "Récompense sélectionnée : "
                            + recompense.getNom());

            lblMessage.setStyle(
                    "-fx-text-fill: #2E8660;");
        });

        return carte;
    }

    private <T> void colonne(
            TableColumn<T, String> col,
            Function<T, String> extracteur) {

        col.setCellValueFactory(
                cell -> new SimpleStringProperty(
                        extracteur.apply(cell.getValue())));
    }

    private void afficherMessage(
            String texte,
            boolean erreur) {

        lblMessage.setText(texte);

        lblMessage.setStyle(
                erreur
                        ? "-fx-text-fill: #c62828;"
                        : "-fx-text-fill: #2e7d32;"
        );
    }

    private void masquerMessage() {
        lblMessage.setText("");
    }
}