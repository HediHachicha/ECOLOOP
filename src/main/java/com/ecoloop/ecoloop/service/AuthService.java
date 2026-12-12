package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.Administrateur;
import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Utilisateur;
import java.time.LocalDate;
import java.util.ArrayList;

public class AuthService {

    private static final ArrayList<Utilisateur> utilisateurs = new ArrayList<>();
    private static Utilisateur utilisateurConnecte = null;
    private static int prochainId = 1;
    private static boolean comptesInit = false;

    public AuthService() {
        initialiserComptesParDefaut();
    }

    private void initialiserComptesParDefaut() {
        if (!comptesInit) {
            comptesInit = true;

            ajouterUtilisateur(new Administrateur(
                    prochainId++, "Hachicha", "Hedi", "admin@ecoloop.tn", "admin123",
                    "20100100", "ADM-001", "Direction Environnement",
                    LocalDate.of(2024, 1, 10), "Administrateur Système"
            ));

            ajouterUtilisateur(new AgentMunicipal(
                    prochainId++, "Azzouz", "Mariem", "agent@ecoloop.tn", "agent123",
                    "20200200", "AGT-014", "Propreté Urbaine",
                    LocalDate.of(2024, 3, 15), "Zone Centre-Ville"
            ));

            ajouterUtilisateur(new Citoyen(
                    prochainId++, "Moatemri", "Fourat", "citoyen@ecoloop.tn", "citoyen123",
                    "20300300", "12 Avenue Habib Bourguiba", "Ariana Centre"
            ));

            Citoyen compteDesactive = new Citoyen(
                    prochainId++, "Test", "Bloque", "bloque@ecoloop.tn", "bloque123",
                    "20400400", "5 Rue de la République", "Ennasr"
            );
            compteDesactive.setActif(false);
            ajouterUtilisateur(compteDesactive);
        }
    }

    public Utilisateur connecter(String email, String motDePasse) {
        if (email == null || email.trim().isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            throw new IllegalArgumentException("Veuillez saisir votre adresse email et votre mot de passe.");
        }

        String emailNormalise = email.trim();

        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(emailNormalise)) {
                if (!u.getMotDePasse().equals(motDePasse)) {
                    throw new IllegalArgumentException("Mot de passe incorrect.");
                }
                if (!u.isActif()) {
                    throw new IllegalArgumentException("Ce compte est désactivé. Contactez un administrateur.");
                }
                utilisateurConnecte = u;
                return u;
            }
        }

        throw new IllegalArgumentException("Aucun compte trouvé avec cette adresse email.");
    }

    public void deconnecter() {
        utilisateurConnecte = null;
    }

    public Citoyen inscrireCitoyen(String nom, String prenom, String email, String motDePasse,
                                   String telephone, String adresse, String quartier) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (prenom == null || prenom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'adresse email est obligatoire.");
        }
        String emailNettoye = email.trim();
        if (!emailNettoye.contains("@") || !emailNettoye.contains(".")) {
            throw new IllegalArgumentException("Le format de l'adresse email est invalide.");
        }
        if (emailExiste(emailNettoye)) {
            throw new IllegalArgumentException("Cette adresse email est déjà utilisée.");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (telephone == null || telephone.trim().isEmpty()) {
            throw new IllegalArgumentException("Le numéro de téléphone est obligatoire.");
        }
        if (adresse == null || adresse.trim().isEmpty()) {
            throw new IllegalArgumentException("L'adresse postale est obligatoire.");
        }
        if (quartier == null || quartier.trim().isEmpty()) {
            throw new IllegalArgumentException("Le quartier est obligatoire.");
        }

        Citoyen nouveauCitoyen = new Citoyen(
                prochainId++,
                nom.trim(),
                prenom.trim(),
                emailNettoye,
                motDePasse,
                telephone.trim(),
                adresse.trim(),
                quartier.trim()
        );

        utilisateurs.add(nouveauCitoyen);
        return nouveauCitoyen;
    }

    public boolean verifierAcces(String roleRequis) {
        if (utilisateurConnecte == null || !utilisateurConnecte.isActif() || roleRequis == null) {
            return false;
        }
        return roleRequis.equals(utilisateurConnecte.getRole());
    }

    public void exigerRole(String roleRequis) {
        if (!verifierAcces(roleRequis)) {
            throw new SecurityException("Accès refusé : privilèges " + roleRequis + " requis.");
        }
    }

    public boolean estConnecte() {
        return utilisateurConnecte != null && utilisateurConnecte.isActif();
    }

    public boolean estCitoyen() {
        return verifierAcces(Utilisateur.ROLE_CITOYEN);
    }

    public boolean estAgent() {
        return verifierAcces(Utilisateur.ROLE_AGENT);
    }

    public boolean estAdmin() {
        return verifierAcces(Utilisateur.ROLE_ADMIN);
    }

    public boolean emailExiste(String email) {
        if (email == null) {
            return false;
        }
        String emailNettoye = email.trim();
        for (Utilisateur u : utilisateurs) {
            if (u.getEmail().equalsIgnoreCase(emailNettoye)) {
                return true;
            }
        }
        return false;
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