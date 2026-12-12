package com.ecoloop.ecoloop.model;

import com.ecoloop.ecoloop.service.Verifiable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dépôt de déchets recyclables enregistré par un agent pour un citoyen.
 * Pas d'enum (consigne de l'équipe) : les statuts sont des constantes String.
 */
public class Depot implements Verifiable {

    // ---- Statuts possibles (constantes String, pas d'enum) ----
    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_VALIDE = "VALIDE";
    public static final String STATUT_REFUSE = "REFUSE";

    /** Poids maximum accepté pour une seule ligne (contrôle de conformité). */
    public static final double POIDS_MAX_PAR_LIGNE_KG = 200.0;

    private int id;
    private LocalDateTime dateDepot;
    private int totalEP;
    private String statut;
    private boolean dejaCredite;   // sécurité anti-doublon : true = points déjà donnés
    private String motifRefus;

    private Citoyen citoyen;
    private AgentMunicipal agent;
    private PointCollecte pointCollecte;
    private final ArrayList<LigneDepot> lignes = new ArrayList<>();

    public Depot(int id, Citoyen citoyen, AgentMunicipal agent, PointCollecte pointCollecte) {
        this.id = id;
        this.citoyen = citoyen;
        this.agent = agent;
        this.pointCollecte = pointCollecte;
        this.dateDepot = LocalDateTime.now();
        this.statut = STATUT_EN_ATTENTE;
        this.dejaCredite = false;
        this.totalEP = 0;
    }

    /** Ajoute une ligne (type + poids). Impossible une fois le dépôt traité. */
    public void ajouterLigne(TypeDechet type, double poidsKg) {
        if (!STATUT_EN_ATTENTE.equals(statut)) {
            throw new IllegalStateException("Le dépôt est déjà traité : impossible d'ajouter une ligne.");
        }
        lignes.add(new LigneDepot(lignes.size() + 1, type, poidsKg));
    }

    /** Additionne les EP de toutes les lignes. */
    public int calculerTotalEP() {
        int total = 0;
        for (LigneDepot l : lignes) {
            total += l.calculerEpLigne();
        }
        totalEP = total;
        return totalEP;
    }

    /** Contrôle de conformité (interface Verifiable). Remplit motifRefus si non conforme. */
    @Override
    public boolean verifierConformite() {
        motifRefus = null;
        if (citoyen == null) {
            motifRefus = "Citoyen introuvable.";
            return false;
        }
        if (pointCollecte == null) {
            motifRefus = "Aucun point de collecte sélectionné.";
            return false;
        }
        if (!pointCollecte.isActif()) {
            motifRefus = "Le point de collecte « " + pointCollecte.getNom() + " » est inactif.";
            return false;
        }
        if (lignes.isEmpty()) {
            motifRefus = "Le dépôt ne contient aucune ligne.";
            return false;
        }
        for (LigneDepot l : lignes) {
            if (l.getType() == null) {
                motifRefus = "Une ligne n'a pas de type de déchet.";
                return false;
            }
            if (l.getPoidsKg() <= 0) {
                motifRefus = "Le poids doit être strictement positif (" + l.getType().getNom() + ").";
                return false;
            }
            if (l.getPoidsKg() > POIDS_MAX_PAR_LIGNE_KG) {
                motifRefus = "Poids trop élevé pour " + l.getType().getNom()
                        + " (maximum " + POIDS_MAX_PAR_LIGNE_KG + " kg par ligne).";
                return false;
            }
            if (!pointCollecte.accepteType(l.getType())) {
                motifRefus = "Le point « " + pointCollecte.getNom() + " » n'accepte pas : "
                        + l.getType().getNom() + ".";
                return false;
            }
        }
        if (calculerTotalEP() <= 0) {
            motifRefus = "Quantité trop faible pour générer des Eco Points.";
            return false;
        }
        return true;
    }

    @Override
    public String getMotifRefus() { return motifRefus; }

    public int getId() { return id; }
    public LocalDateTime getDateDepot() { return dateDepot; }
    public int getTotalEP() { return totalEP; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public boolean isDejaCredite() { return dejaCredite; }
    public void setDejaCredite(boolean dejaCredite) { this.dejaCredite = dejaCredite; }
    public Citoyen getCitoyen() { return citoyen; }
    public AgentMunicipal getAgent() { return agent; }
    public PointCollecte getPointCollecte() { return pointCollecte; }
    public ArrayList<LigneDepot> getLignes() { return new ArrayList<>(lignes); }
}