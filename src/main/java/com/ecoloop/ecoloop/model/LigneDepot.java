package com.ecoloop.ecoloop.model;

/** Une ligne d'un dépôt : un type de déchet + un poids + les EP correspondants. */
public class LigneDepot {

    private int id;
    private TypeDechet type;
    private double poidsKg;
    private int epLigne;

    public LigneDepot(int id, TypeDechet type, double poidsKg) {
        this.id = id;
        this.type = type;
        this.poidsKg = poidsKg;
        calculerEpLigne();
    }

    /** Recalcule et retourne les EP de cette ligne. */
    public int calculerEpLigne() {
        epLigne = (type == null) ? 0 : type.calculerEP(poidsKg);
        return epLigne;
    }

    public int getId() { return id; }
    public TypeDechet getType() { return type; }
    public double getPoidsKg() { return poidsKg; }
    public int getEpLigne() { return epLigne; }
}