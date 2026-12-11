package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.Administrateur;
import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.PointCollecte;
import com.ecoloop.ecoloop.model.TypeDechet;
import com.ecoloop.ecoloop.model.Utilisateur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Jeu de données de démonstration (types de déchets + points de collecte + comptes de test).
 * Dans Main : DepotService depotService = DepotDemoData.creerService();
 * Si AdminService gère déjà ces listes, lui passer plutôt les mêmes listes (voir DepotService).
 */
public final class DepotDemoData {

    private DepotDemoData() { }

    /** Crée un DepotService déjà rempli avec les données de démonstration. */
    public static DepotService creerService() {
        TypeDechet plastique = new TypeDechet(1, "Plastique", 10);
        TypeDechet papier = new TypeDechet(2, "Papier / Carton", 5);
        TypeDechet verre = new TypeDechet(3, "Verre", 4);
        TypeDechet metal = new TypeDechet(4, "Métal", 12);

        PointCollecte lac = new PointCollecte(1, "Point Les Berges du Lac", "Rue du Lac Malaren", "Tunis", true);
        lac.ajouterTypeAccepte(plastique);
        lac.ajouterTypeAccepte(papier);
        lac.ajouterTypeAccepte(verre);
        lac.ajouterTypeAccepte(metal);

        PointCollecte ariana = new PointCollecte(2, "Point Ariana Centre", "Avenue centrale", "Ariana", true);
        ariana.ajouterTypeAccepte(plastique);
        ariana.ajouterTypeAccepte(papier);
        ariana.ajouterTypeAccepte(verre);

        PointCollecte carthage = new PointCollecte(3, "Point Carthage", "Près de la gare TGM", "Carthage", true);
        carthage.ajouterTypeAccepte(plastique);
        carthage.ajouterTypeAccepte(metal);

        PointCollecte ferme = new PointCollecte(4, "Point Sfax (en travaux)", "Centre-ville", "Sfax", false);
        ferme.ajouterTypeAccepte(plastique);

        ArrayList<TypeDechet> listeTypes = new ArrayList<>(java.util.Arrays.asList(plastique, papier, verre, metal));
        ArrayList<PointCollecte> listePoints = new ArrayList<>(java.util.Arrays.asList(lac, ariana, carthage, ferme));
        return new DepotService(listePoints, listeTypes);
    }

    /** Crée 3 comptes de test (citoyen, agent, admin) dans AuthService. */
    public static void creerComptesDeTest() {
        AuthService auth = new AuthService();
        if (!auth.emailExiste("citoyen@ecoloop.tn")) {
            auth.ajouterUtilisateur(new Citoyen(0, "Ben Salah", "Amine", "citoyen@ecoloop.tn",
                    "citoyen123", "20123456", "Rue de la Liberté", "Ariana"));
        }
        if (!auth.emailExiste("agent@ecoloop.tn")) {
            auth.ajouterUtilisateur(new AgentMunicipal(0, "Trabelsi", "Sami", "agent@ecoloop.tn",
                    "agent123", "22123456", "AG-001", "Propreté urbaine",
                    LocalDate.of(2024, 9, 1), "Tunis"));
        }
        if (!auth.emailExiste("admin@ecoloop.tn")) {
            auth.ajouterUtilisateur(new Administrateur(0, "Admin", "ECOLOOP", "admin@ecoloop.tn",
                    "admin123", "71123456", "AD-001", "Direction",
                    LocalDate.of(2024, 1, 1), "Administrateur système"));
        }
    }

    /** Retrouve un citoyen à partir de son e-mail (utilisé par DepotController). */
    public static Citoyen trouverCitoyenParEmail(String email) {
        if (email == null) {
            return null;
        }
        AuthService auth = new AuthService();
        for (Utilisateur u : auth.getUtilisateurs()) {
            if (u instanceof Citoyen && u.getEmail().equalsIgnoreCase(email.trim())) {
                return (Citoyen) u;
            }
        }
        return null;
    }

    /** Retrouve l'agent municipal de test. */
    public static AgentMunicipal trouverAgentDeTest() {
        AuthService auth = new AuthService();
        for (Utilisateur u : auth.getUtilisateurs()) {
            if (u instanceof AgentMunicipal) {
                return (AgentMunicipal) u;
            }
        }
        return null;
    }

    // TODO : ajouter les récompenses de démo quand Mariem Amri aura fusionné la classe Recompense
}