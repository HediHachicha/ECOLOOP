package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Utilisateur;
import java.util.ArrayList;

public class AuthService {

    private static final ArrayList<Utilisateur> utilisateurs = new ArrayList<>();
    private static Utilisateur utilisateurConnecte = null;
    private static int prochainId = 1;

    public AuthService() {
    }

    public Utilisateur connecter(String email, String motDePasse) {
        // TODO Jour 2 : vérifier email, mot de passe et statut actif
        if (email == null || motDePasse == null) {
            return null;
        }
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(email.trim())
                    && u.getMotDePasse().equals(motDePasse)
                    && u.isActif()) {
                utilisateurConnecte = u;
                return u;
            }
        }
        return null;
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }

    public Citoyen inscrireCitoyen(String nom, String prenom, String email, String motDePasse,
                                   String telephone, String adresse, String quartier) {
        // TODO Jour 2 : valider les champs et vérifier l'unicité de l'email
        if (emailExiste(email)) {
            return null;
        }
        Citoyen nouveauCitoyen = new Citoyen(
                prochainId++, nom, prenom, email.trim(), motDePasse, telephone, adresse, quartier
        );
        utilisateurs.add(nouveauCitoyen);
        return nouveauCitoyen;
    }

    public boolean verifierAcces(String roleRequis) {
        return utilisateurConnecte != null
                && utilisateurConnecte.isActif()
                && roleRequis != null
                && roleRequis.equals(utilisateurConnecte.getRole());
    }

    public boolean emailExiste(String email) {
        if (email == null) return false;
        return utilisateurs.stream()
                .anyMatch(u -> u.getEmail().equalsIgnoreCase(email.trim()));
    }

    public void ajouterUtilisateur(Utilisateur utilisateur) {
        if (utilisateur != null && !emailExiste(utilisateur.getEmail())) {
            if (utilisateur.getId() <= 0) {
                utilisateur.setId(prochainId++);
            }
            utilisateurs.add(utilisateur);
        }
    }

    public ArrayList<Utilisateur> getUtilisateurs() {
        return utilisateurs;
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }
}