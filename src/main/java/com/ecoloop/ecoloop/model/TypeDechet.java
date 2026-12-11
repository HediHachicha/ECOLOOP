package com.ecoloop.ecoloop.model;

/** Type de déchet recyclable (ex. Plastique, Verre) avec son taux d'Eco Points par kg. */
public class TypeDechet {

    private int id;
    private String nom;
    private double tauxEpParKg;

    public TypeDechet(int id, String nom, double tauxEpParKg) {
        this.id = id;
        this.nom = nom;
        this.tauxEpParKg = tauxEpParKg;
    }

    /** Calcule les Eco Points pour un poids donné (arrondi à l'entier le plus proche). */
    public int calculerEP(double poidsKg) {
        if (poidsKg <= 0) {
            return 0;
        }
        return (int) Math.round(poidsKg * tauxEpParKg);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public double getTauxEpParKg() { return tauxEpParKg; }
    public void setTauxEpParKg(double tauxEpParKg) { this.tauxEpParKg = tauxEpParKg; }

    /** Utilisé par les ComboBox JavaFX pour afficher le nom. */
    @Override
    public String toString() { return nom; }
}