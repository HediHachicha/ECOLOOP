package com.ecoloop.ecoloop.model;

import java.util.ArrayList;

/**
 * Portefeuille d'Eco Points d'un citoyen.
 * Règle de fiabilité : le solde ne peut JAMAIS devenir négatif.
 */
public class PortefeuilleEP {

    private int solde;
    private final ArrayList<TransactionEP> transactions = new ArrayList<>();
    private int prochainIdTransaction = 1;

    public PortefeuilleEP() {
        this.solde = 0;
    }

    /** Ajoute des EP (ex. dépôt validé, intervention clôturée). */
    public synchronized TransactionEP crediter(int montant, String description) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant à créditer doit être strictement positif.");
        }
        solde += montant;
        TransactionEP t = new TransactionEP(prochainIdTransaction++, TransactionEP.TYPE_CREDIT,
                montant, description, solde);
        transactions.add(t);
        return t;
    }

    /** Retire des EP. Refuse si le solde est insuffisant (jamais de solde négatif). */
    public synchronized TransactionEP debiter(int montant, String description) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant à débiter doit être strictement positif.");
        }
        if (!peutDebiter(montant)) {
            throw new IllegalStateException("Solde insuffisant : " + solde + " EP disponibles, "
                    + montant + " EP demandés.");
        }
        solde -= montant;
        TransactionEP t = new TransactionEP(prochainIdTransaction++, TransactionEP.TYPE_DEBIT,
                montant, description, solde);
        transactions.add(t);
        return t;
    }

    public boolean peutDebiter(int montant) {
        return montant > 0 && montant <= solde;
    }

    public int getSolde() { return solde; }

    /** Copie de l'historique (le plus ancien en premier). */
    public ArrayList<TransactionEP> getTransactions() { return new ArrayList<>(transactions); }
}