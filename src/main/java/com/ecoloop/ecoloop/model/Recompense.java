package com.ecoloop.ecoloop.model;

/** Récompense du catalogue, échangeable contre des Eco Points. */
public class Recompense {

    private int id;
    private String nom;
    private String description;
    private int coutEP;
    private int stock;
    private boolean actif;

    public Recompense(int id, String nom, String description, int coutEP, int stock) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.coutEP = coutEP;
        this.stock = Math.max(0, stock);
        this.actif = true;
    }

    public boolean isDisponible() { return actif && stock > 0; }

    /** Retire une unité du stock. Refuse si la récompense est en rupture. */
    public void decrementerStock() {
        if (stock <= 0) {
            throw new IllegalStateException("Récompense en rupture de stock : " + nom);
        }
        stock--;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getCoutEP() { return coutEP; }
    public void setCoutEP(int coutEP) { this.coutEP = coutEP; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = Math.max(0, stock); }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() { return nom + " (" + coutEP + " EP)"; }
}