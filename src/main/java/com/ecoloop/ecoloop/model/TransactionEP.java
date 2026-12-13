package com.ecoloop.ecoloop.model;

import java.time.LocalDateTime;

/**
 * Mouvement du portefeuille d'Eco Points (crédit ou débit).
 * Pas d'enum (consigne de l'équipe) : le type est une constante String.
 */
public class TransactionEP {

    public static final String TYPE_CREDIT = "CREDIT";
    public static final String TYPE_DEBIT = "DEBIT";

    private final int id;
    private final LocalDateTime date;
    private final String type;
    private final int montant;
    private final String description;
    private final int soldeApres;

    public TransactionEP(int id, String type, int montant, String description, int soldeApres) {
        this.id = id;
        this.date = LocalDateTime.now();
        this.type = type;
        this.montant = montant;
        this.description = description;
        this.soldeApres = soldeApres;
    }

    public int getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public String getType() { return type; }
    public int getMontant() { return montant; }
    public String getDescription() { return description; }
    public int getSoldeApres() { return soldeApres; }

    @Override
    public String toString() {
        String signe = TYPE_CREDIT.equals(type) ? "+" : "-";
        return signe + montant + " EP | " + description + " | solde : " + soldeApres;
    }
}