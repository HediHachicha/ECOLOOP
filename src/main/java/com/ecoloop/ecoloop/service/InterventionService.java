package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Intervention;
import com.ecoloop.ecoloop.model.Signalement;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Service métier : Espace Agent municipal — volet Interventions.
 * Prise en charge, planification, démarrage, clôture (avec attribution
 * automatique des EP au citoyen) et filtres de recherche.
 */
public class InterventionService {

    /** Eco Points attribués au citoyen quand son signalement est résolu. */
    public static final int EP_PAR_INTERVENTION = 10;

    // Liste partagée par tous les écrans (même principe que SignalementService)
    private static final ArrayList<Intervention> interventions = new ArrayList<>();

    private final SignalementService signalementService = new SignalementService();

    /** Prise en charge + planification : crée l'intervention (PLANIFIEE). */
    public Intervention prendreEnCharge(Signalement s, AgentMunicipal agent, LocalDateTime datePlanifiee) {
        if (s == null) {
            throw new IllegalArgumentException("Sélectionnez un signalement.");
        }
        if (agent == null) {
            throw new IllegalArgumentException("Seul un agent municipal peut prendre en charge un signalement.");
        }
        if (datePlanifiee == null) {
            throw new IllegalArgumentException("Choisissez une date de planification.");
        }
        if (!Signalement.EN_ATTENTE.equals(s.getStatut())) {
            throw new IllegalArgumentException("Ce signalement est déjà pris en charge ou clos.");
        }
        Intervention i = new Intervention(s, agent, datePlanifiee);
        interventions.add(i);
        signalementService.changerStatut(s.getId(), Signalement.PRIS_EN_CHARGE);
        return i;
    }

    /** PLANIFIEE -> EN_COURS. */
    public void demarrer(Signalement s) {
        Intervention i = trouverActive(s);
        if (i == null) {
            throw new IllegalArgumentException("Ce signalement n'a pas d'intervention planifiée.");
        }
        if (!i.demarrer()) {
            throw new IllegalArgumentException("Cette intervention est déjà démarrée.");
        }
        signalementService.changerStatut(s.getId(), Signalement.EN_COURS);
    }

    /**
     * EN_COURS -> TERMINEE, signalement RESOLU, puis crédit automatique des EP.
     * Anti-doublon : terminer() refuse une intervention qui n'est plus EN_COURS,
     * donc les points ne peuvent être attribués qu'une seule fois.
     * @return le nombre d'EP crédités
     */
    public int cloturer(Signalement s, String commentaire) {
        Intervention i = trouverActive(s);
        if (i == null) {
            throw new IllegalArgumentException("Ce signalement n'a pas d'intervention à clôturer.");
        }
        if (!i.terminer(commentaire)) {
            throw new IllegalArgumentException("Démarrez l'intervention avant de la clôturer.");
        }
        signalementService.changerStatut(s.getId(), Signalement.RESOLU);

        Citoyen citoyen = s.getCitoyen();
        citoyen.getPortefeuille().crediter(EP_PAR_INTERVENTION,
                "Signalement n°" + s.getId() + " résolu");
        citoyen.notifier("Vous avez reçu " + EP_PAR_INTERVENTION
                + " Eco Points pour le signalement n°" + s.getId() + ".");
        return EP_PAR_INTERVENTION;
    }

    /** Rejette un signalement qui n'est pas encore pris en charge. */
    public void rejeter(Signalement s) {
        if (s == null) {
            throw new IllegalArgumentException("Sélectionnez un signalement.");
        }
        if (!Signalement.EN_ATTENTE.equals(s.getStatut())) {
            throw new IllegalArgumentException("Seul un signalement en attente peut être rejeté.");
        }
        signalementService.changerStatut(s.getId(), Signalement.REJETE);
    }

    /** Annule l'intervention active : le signalement redevient EN_ATTENTE. */
    public void annuler(Signalement s) {
        Intervention i = trouverActive(s);
        if (i == null) {
            throw new IllegalArgumentException("Ce signalement n'a pas d'intervention à annuler.");
        }
        i.annuler();
        signalementService.changerStatut(s.getId(), Signalement.EN_ATTENTE);
    }

    /** Intervention en cours de traitement (PLANIFIEE ou EN_COURS) d'un signalement, sinon null. */
    public Intervention trouverActive(Signalement s) {
        for (int k = interventions.size() - 1; k >= 0; k--) {
            Intervention i = interventions.get(k);
            if (i.getSignalement().equals(s)
                    && (Intervention.PLANIFIEE.equals(i.getStatut())
                        || Intervention.EN_COURS.equals(i.getStatut()))) {
                return i;
            }
        }
        return null;
    }

    /** Filtres de recherche. Une valeur null ou vide = pas de filtre. */
    public ArrayList<Signalement> filtrer(ArrayList<Signalement> source,
                                          String statut, String categorie, String zone) {
        ArrayList<Signalement> resultat = new ArrayList<>();
        for (Signalement s : source) {
            boolean ok = vide(statut) || statut.equals(s.getStatut());
            ok = ok && (vide(categorie) || s.getCategorie().getNom().equalsIgnoreCase(categorie.trim()));
            ok = ok && (vide(zone)
                    || s.getLocalisation().toLowerCase().contains(zone.trim().toLowerCase()));
            if (ok) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    /** Historique des interventions d'un agent (copie de la liste). */
    public ArrayList<Intervention> getHistorique(AgentMunicipal agent) {
        ArrayList<Intervention> resultat = new ArrayList<>();
        for (Intervention i : interventions) {
            if (agent == null || i.getAgent().equals(agent)) {
                resultat.add(i);
            }
        }
        return resultat;
    }

    private static boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }
}