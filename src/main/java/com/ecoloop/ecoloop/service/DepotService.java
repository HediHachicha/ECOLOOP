package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Depot;
import com.ecoloop.ecoloop.model.LigneDepot;
import com.ecoloop.ecoloop.model.PointCollecte;
import com.ecoloop.ecoloop.model.TypeDechet;

import java.util.ArrayList;
import java.util.List;

/**
 * Service métier des dépôts : enregistrement, calcul des Eco Points,
 * contrôle de conformité (Verifiable) et sécurité anti-doublon (dejaCredite).
 *
 * Les listes de points de collecte et de types de déchets peuvent être PARTAGÉES
 * avec AdminService (Hedi) : on passe les mêmes listes aux deux constructeurs.
 */
public class DepotService {

    private final List<PointCollecte> pointsCollecte;
    private final List<TypeDechet> typesDechet;
    private final List<Depot> depots = new ArrayList<>();
    private int prochainIdDepot = 1;

    public DepotService() {
        this(new ArrayList<>(), new ArrayList<>());
    }

    public DepotService(List<PointCollecte> pointsCollecte, List<TypeDechet> typesDechet) {
        this.pointsCollecte = pointsCollecte;
        this.typesDechet = typesDechet;
    }

    // ------------------------------------------------------------------
    //  Enregistrement et traitement d'un dépôt
    // ------------------------------------------------------------------

    /**
     * Crée le dépôt, ajoute ses lignes, puis le traite (contrôle + crédit des EP).
     * @return le dépôt, avec son statut final (VALIDE ou REFUSE)
     */
    public synchronized Depot enregistrerDepot(Citoyen citoyen, AgentMunicipal agent,
                                               PointCollecte point, List<LigneDepot> lignes) {
        Depot depot = new Depot(prochainIdDepot++, citoyen, agent, point);
        if (lignes != null) {
            for (LigneDepot l : lignes) {
                depot.ajouterLigne(l.getType(), l.getPoidsKg());
            }
        }
        depots.add(depot);
        traiterDepot(depot);
        return depot;
    }

    /**
     * Contrôle le dépôt puis crédite le citoyen UNE SEULE FOIS.
     * @return true si le dépôt vient d'être validé et crédité ; false s'il est refusé
     *         ou s'il avait déjà été traité (anti-doublon).
     */
    public synchronized boolean traiterDepot(Depot depot) {
        if (depot == null) {
            throw new IllegalArgumentException("Dépôt null.");
        }
        // Anti-doublon : déjà crédité ou déjà traité => on ne refait rien.
        if (depot.isDejaCredite() || !Depot.STATUT_EN_ATTENTE.equals(depot.getStatut())) {
            return false;
        }

        if (!depot.verifierConformite()) {
            depot.setStatut(Depot.STATUT_REFUSE);
            if (depot.getCitoyen() != null) {
                depot.getCitoyen().envoyerNotification(
                        "Votre dépôt n°" + depot.getId() + " a été refusé : " + depot.getMotifRefus());
            }
            return false;
        }

        int total = depot.calculerTotalEP();
        // Si le crédit échoue (exception), le dépôt reste EN_ATTENTE et dejaCredite reste false.
        depot.getCitoyen().getPortefeuille().crediter(total,
                "Dépôt n°" + depot.getId() + " – " + depot.getPointCollecte().getNom());
        depot.setDejaCredite(true);
        depot.setStatut(Depot.STATUT_VALIDE);

        depot.getCitoyen().envoyerNotification(
                "Votre dépôt n°" + depot.getId() + " est validé : +" + total + " Eco Points !");
        return true;
    }

    // ------------------------------------------------------------------
    //  Consultation
    // ------------------------------------------------------------------

    public List<PointCollecte> getPointsCollecte() { return new ArrayList<>(pointsCollecte); }

    public List<PointCollecte> getPointsActifs() {
        List<PointCollecte> res = new ArrayList<>();
        for (PointCollecte p : pointsCollecte) {
            if (p.isActif()) {
                res.add(p);
            }
        }
        return res;
    }

    /** Recherche par ville (insensible à la casse). Texte vide = tous les points. */
    public List<PointCollecte> rechercherPointsParVille(String ville) {
        List<PointCollecte> res = new ArrayList<>();
        String v = (ville == null) ? "" : ville.trim().toLowerCase();
        for (PointCollecte p : pointsCollecte) {
            if (v.isEmpty() || p.getVille().toLowerCase().contains(v)) {
                res.add(p);
            }
        }
        return res;
    }

    public List<TypeDechet> getTypesDechet() { return new ArrayList<>(typesDechet); }

    public List<Depot> getTousLesDepots() { return new ArrayList<>(depots); }

    public List<Depot> getDepotsDuCitoyen(Citoyen citoyen) {
        List<Depot> res = new ArrayList<>();
        for (Depot d : depots) {
            if (d.getCitoyen() == citoyen) {
                res.add(d);
            }
        }
        return res;
    }

    public List<Depot> getDepotsDeAgent(AgentMunicipal agent) {
        List<Depot> res = new ArrayList<>();
        for (Depot d : depots) {
            if (d.getAgent() == agent) {
                res.add(d);
            }
        }
        return res;
    }
}