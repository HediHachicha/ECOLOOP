package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.PointCollecte;
import com.ecoloop.ecoloop.model.TypeDechet;

import java.util.ArrayList;
import java.util.List;

/**
 * Jeu de données de démonstration (types de déchets + points de collecte).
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
}