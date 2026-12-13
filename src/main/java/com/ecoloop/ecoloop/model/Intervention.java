package com.ecoloop.ecoloop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Le nettoyage planifié par un agent municipal pour un signalement.
 * Cycle de vie : PLANIFIEE -> EN_COURS -> TERMINEE (ou ANNULEE).
 */
public class Intervention {

    public static final String PLANIFIEE = "PLANIFIEE";
    public static final String EN_COURS = "EN_COURS";
    public static final String TERMINEE = "TERMINEE";
    public static final String ANNULEE = "ANNULEE";

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static int compteur = 0;

    private final int id;
    private final Signalement signalement;   // association : le signalement traité
    private final AgentMunicipal agent;      // association : l'agent responsable
    private LocalDateTime datePlanifiee;
    private LocalDateTime dateFin;           // null tant que l'intervention n'est pas terminée
    private String commentaire;
    private String statut;

    public Intervention(Signalement signalement, AgentMunicipal agent, LocalDateTime datePlanifiee) {
        compteur++;
        this.id = compteur;
        this.signalement = signalement;
        this.agent = agent;
        this.datePlanifiee = datePlanifiee;
        this.dateFin = null;
        this.commentaire = "";
        this.statut = PLANIFIEE;
    }

    public int getId()                      { return id; }
    public Signalement getSignalement()     { return signalement; }
    public AgentMunicipal getAgent()        { return agent; }
    public LocalDateTime getDatePlanifiee() { return datePlanifiee; }
    public LocalDateTime getDateFin()       { return dateFin; }
    public String getCommentaire()          { return commentaire; }
    public String getStatut()               { return statut; }


    /** On ne replanifie qu'une intervention encore planifiée. */
    public void setDatePlanifiee(LocalDateTime datePlanifiee) {
        if (!PLANIFIEE.equals(statut)) {
            System.out.println("Seule une intervention planifiée peut être replanifiée.");
            return;
        }
        this.datePlanifiee = datePlanifiee;
    }


    /** PLANIFIEE -> EN_COURS */
    public boolean demarrer() {
        if (!PLANIFIEE.equals(statut)) {
            System.out.println("Impossible de démarrer : l'intervention n'est pas planifiée.");
            return false;
        }
        statut = EN_COURS;
        return true;
    }

    /** EN_COURS -> TERMINEE ; la date de fin est fixée automatiquement. */
    public boolean terminer(String commentaire) {
        if (!EN_COURS.equals(statut)) {
            System.out.println("Impossible de terminer : l'intervention n'est pas en cours.");
            return false;
        }
        this.commentaire = (commentaire == null) ? "" : commentaire.trim();
        this.dateFin = LocalDateTime.now();
        statut = TERMINEE;
        return true;
    }

    /** Annulation possible tant que l'intervention n'est ni terminée ni déjà annulée. */
    public boolean annuler() {
        if (TERMINEE.equals(statut) || ANNULEE.equals(statut)) {
            System.out.println("Impossible d'annuler cette intervention.");
            return false;
        }
        statut = ANNULEE;
        return true;
    }

     @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Intervention)) return false;
        Intervention autre = (Intervention) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        String fin = (dateFin == null) ? "en attente" : dateFin.format(FORMAT);
        return "Intervention n°" + id + " [" + statut + "] signalement n°" + signalement.getId()
                + " - agent " + agent.getNomComplet()
                + " - prévue le " + datePlanifiee.format(FORMAT)
                + " - fin : " + fin;
    }
}