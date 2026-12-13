package com.ecoloop.ecoloop.model;

import com.ecoloop.ecoloop.service.Verifiable;

import java.time.LocalDateTime;

/**
 * Demande d'échange d'une récompense contre des Eco Points.
 * Pas d'enum (consigne de l'équipe) : statuts en constantes String.
 */
public class Echange implements Verifiable {

    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_VALIDE = "VALIDE";
    public static final String STATUT_REFUSE = "REFUSE";

    private final int id;
    private final LocalDateTime date;
    private final Citoyen citoyen;
    private final Recompense recompense;
    private final int coutEP;          // coût figé au moment de la demande
    private String statut;
    private String motifRefus;

    public Echange(int id, Citoyen citoyen, Recompense recompense) {
        this.id = id;
        this.date = LocalDateTime.now();
        this.citoyen = citoyen;
        this.recompense = recompense;
        this.coutEP = recompense != null ? recompense.getCoutEP() : 0;
        this.statut = STATUT_EN_ATTENTE;
    }

    /** Contrôle solde + stock (interface Verifiable). Remplit motifRefus si non conforme. */
    @Override
    public boolean verifierConformite() {
        motifRefus = null;
        if (citoyen == null) {
            motifRefus = "Citoyen introuvable.";
            return false;
        }
        if (recompense == null) {
            motifRefus = "Aucune récompense sélectionnée.";
            return false;
        }
        if (!recompense.isActif()) {
            motifRefus = "La récompense « " + recompense.getNom() + " » n'est plus proposée.";
            return false;
        }
        if (recompense.getStock() <= 0) {
            motifRefus = "La récompense « " + recompense.getNom() + " » est en rupture de stock.";
            return false;
        }
        if (!citoyen.getPortefeuille().peutDebiter(coutEP)) {
            motifRefus = "Solde insuffisant : " + citoyen.getPortefeuille().getSolde()
                    + " EP disponibles, " + coutEP + " EP nécessaires.";
            return false;
        }
        return true;
    }

    @Override
    public String getMotifRefus() { return motifRefus; }

    public int getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public Citoyen getCitoyen() { return citoyen; }
    public Recompense getRecompense() { return recompense; }
    public int getCoutEP() { return coutEP; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
