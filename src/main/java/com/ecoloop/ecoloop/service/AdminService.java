package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Utilisateur;

import java.time.LocalDate;
import java.util.ArrayList;

public class AdminService {

    private final AuthService authService;

    public AdminService() {
        this.authService = new AuthService();
    }

    // ==================== GESTION DES UTILISATEURS ==================== //

    public AgentMunicipal ajouterAgentMunicipal(String nom, String prenom, String email,
                                                String motDePasse, String telephone,
                                                String matricule, String departement,
                                                String zoneAffectation) {
        if (nom == null || prenom == null  || email == null || motDePasse == null)
            return null;
        if (authService.emailExiste(email))
            return null;
        // id = 0 : AuthService.ajouterUtilisateur() attribue automatiquement le prochain ID
        AgentMunicipal agent = new AgentMunicipal(0, nom, prenom, email, motDePasse,
                telephone, matricule, departement, LocalDate.now(), zoneAffectation);
        authService.ajouterUtilisateur(agent);
        notifierUtilisateur(agent, "Votre compte Agent Municipal ECOLOOP a été créé.");
        return agent;
    }

    public ArrayList<Utilisateur> getTousLesUtilisateurs() {
        return authService.getUtilisateurs();
    }

    public void activerDesactiverCompte(Utilisateur utilisateur, boolean actif) {
        if (utilisateur == null) {
            return;
        }
        utilisateur.setActif(actif);
        String msg;
        if (actif)
            msg = "Votre compte ECOLOOP a été réactivé par un administrateur.";
        else
            msg = "Votre compte ECOLOOP a été désactivé par un administrateur.";
        notifierUtilisateur(utilisateur, msg);
    }

    private void notifierUtilisateur(Notifiable cible, String message) {
        cible.notifier(message);
    }

    public boolean supprimerUtilisateur(int idUtilisateur) {
        Utilisateur connecte = authService.getUtilisateurConnecte();
        if (connecte != null && connecte.getId() == idUtilisateur) {
            return false; // Empêche un administrateur de supprimer son propre compte connecté
        }
        return authService.getUtilisateurs().removeIf(u -> u.getId() == idUtilisateur);
    }

    // ==================== STATISTIQUES GLOBALES ==================== //

    public int getNombreTotalUtilisateurs() {
        return authService.getUtilisateurs().size();
    }

    public int getNombreUtilisateursParRole(String role) {
        int compteur = 0;
        ArrayList<Utilisateur> users = authService.getUtilisateurs();
        for (Utilisateur u : users) {
            if (role != null && role.equals(u.getRole())) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getNombreCitoyens() {
        return getNombreUtilisateursParRole(Utilisateur.ROLE_CITOYEN);
    }

    public int getNombreAgents() {
        return getNombreUtilisateursParRole(Utilisateur.ROLE_AGENT);
    }

    // À compléter dès que Edam (Signalement) et Nouhene (Depot) auront poussé leurs modèles :
    public int getNombreSignalementsResolus() {
        return 0;
    }

    public int getNombreDepotsValides() {
        return 0;
    }

    public int getTotalEPDistribues() {
        return 0;
    }

    // TODO (en attente de Nouhene) : ajouter/modifier/supprimer TypeDechet et PointCollecte
    // TODO (en attente de Mariem Amri) : ajouter/mettreAJourStock/supprimer Recompense
}