package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Signalement;
import com.ecoloop.ecoloop.model.TypeDechet;
import com.ecoloop.ecoloop.model.Utilisateur;
import java.util.ArrayList;

public class SignalementService {

    // Liste partagée par tous les écrans (même principe que AuthService)
    private static final ArrayList<Signalement> signalements = new ArrayList<>();

    private final AuthService authService = new AuthService();

    public Signalement creerSignalement(Citoyen citoyen, TypeDechet categorie,
                                        String localisation, String description, String photo) {
        if (citoyen == null) {
            throw new IllegalArgumentException("Seul un citoyen connecté peut créer un signalement.");
        }
        if (categorie == null) {
            throw new IllegalArgumentException("Veuillez choisir une catégorie.");
        }
        if (localisation == null || localisation.trim().isEmpty()) {
            throw new IllegalArgumentException("La localisation est obligatoire.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("La description est obligatoire.");
        }

        Signalement s = new Signalement(description, localisation, categorie, citoyen);
        if (photo != null) {
            s.setPhoto(photo);
        }
        signalements.add(s);
        notifierAgents(s);
        return s;
    }

    /** Chaque agent municipal reçoit une notification (polymorphisme : u.notifier(...)). */
    private void notifierAgents(Signalement s) {
        for (Utilisateur u : authService.getUtilisateurs()) {
            if (u instanceof AgentMunicipal) {   // traitement réservé à un type précis
                u.notifier("Nouveau signalement n°" + s.getId() + " : "
                        + s.getCategorie().getNom() + " - " + s.getLocalisation());
            }
        }
    }

    public Signalement rechercherSignalement(int id) {
        for (Signalement s : signalements) {
            if (s.getId() == id) return s;
        }
        return null;
    }

    public ArrayList<Signalement> getSignalementsDuCitoyen(Citoyen citoyen) {
        ArrayList<Signalement> resultat = new ArrayList<>();
        for (Signalement s : signalements) {
            if (s.getCitoyen().equals(citoyen)) {
                resultat.add(s);
            }
        }
        return resultat;
    }

    /** Copie de la liste : l'extérieur ne peut pas la modifier directement. */
    public ArrayList<Signalement> getTousLesSignalements() {
        return new ArrayList<>(signalements);
    }

    public void changerStatut(int id, String nouveauStatut) {
        Signalement s = rechercherSignalement(id);
        if (s == null) {
            throw new IllegalArgumentException("Signalement introuvable.");
        }
        if (!s.changerStatut(nouveauStatut)) {
            throw new IllegalArgumentException("Changement de statut refusé.");
        }
        s.getCitoyen().notifier("Votre signalement n°" + s.getId()
                + " est maintenant : " + s.getStatut());
    }
}