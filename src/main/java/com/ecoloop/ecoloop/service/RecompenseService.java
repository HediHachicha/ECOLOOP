package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Echange;
import com.ecoloop.ecoloop.model.Recompense;
import com.ecoloop.ecoloop.model.TransactionEP;

import java.util.ArrayList;

/**
 * Service métier des récompenses : catalogue, échange sécurisé (solde + stock via Verifiable),
 * débit, mise à jour du stock et historique des transactions.
 * Le catalogue est partagé (static) pour que AdminService et l'espace Citoyen voient les mêmes données.
 */
public class RecompenseService {

    private static final ArrayList<Recompense> catalogue = new ArrayList<>();
    private static final ArrayList<Echange> echanges = new ArrayList<>();
    private static int prochainIdRecompense = 1;
    private static int prochainIdEchange = 1;

    static {
        ajouterRecompenseInterne("Sac réutilisable ECOLOOP", "Sac en coton bio.", 50, 20);
        ajouterRecompenseInterne("Gourde inox", "Gourde isotherme 500 ml.", 120, 10);
        ajouterRecompenseInterne("Sacs poubelle biodégradables", "Rouleau de sacs compostables.", 60, 15);
        ajouterRecompenseInterne("Liquide vaisselle écologique", "Flacon 500 ml, formule naturelle.", 70, 12);
        ajouterRecompenseInterne("Lessive écologique", "Lessive liquide sans produits nocifs.", 90, 10);
        ajouterRecompenseInterne("Kit de nettoyage écologique", "Kit complet pour la maison.", 150, 6);
    }

    private static Recompense ajouterRecompenseInterne(String nom, String description, int cout, int stock) {
        Recompense r = new Recompense(prochainIdRecompense++, nom, description, cout, stock);
        catalogue.add(r);
        return r;
    }

    // ==================== Catalogue (utilisable par AdminService) ====================

    public Recompense ajouterRecompense(String nom, String description, int coutEP, int stock) {
        if (nom == null || nom.isBlank() || coutEP <= 0 || stock < 0) {
            return null;
        }
        return ajouterRecompenseInterne(nom.trim(), description, coutEP, stock);
    }

    public boolean modifierStock(Recompense recompense, int nouveauStock) {
        if (recompense == null || nouveauStock < 0) {
            return false;
        }
        recompense.setStock(nouveauStock);
        return true;
    }

    public ArrayList<Recompense> getCatalogue() { return new ArrayList<>(catalogue); }

    /** Récompenses proposées et en stock. */
    public ArrayList<Recompense> getRecompensesDisponibles() {
        ArrayList<Recompense> res = new ArrayList<>();
        for (Recompense r : catalogue) {
            if (r.isDisponible()) {
                res.add(r);
            }
        }
        return res;
    }
    public boolean supprimerRecompense(int idRecompense) {
        return catalogue.removeIf(r -> r.getId() == idRecompense);
    }

    // ==================== Échange ====================

    /**
     * Demande d'échange : vérifie solde + stock (Verifiable), débite le portefeuille,
     * décrémente le stock et notifie le citoyen. En cas de refus, rien n'est débité.
     */
    public synchronized Echange demanderEchange(Citoyen citoyen, Recompense recompense) {
        Echange echange = new Echange(prochainIdEchange++, citoyen, recompense);
        echanges.add(echange);

        if (!echange.verifierConformite()) {
            echange.setStatut(Echange.STATUT_REFUSE);
            if (citoyen != null) {
                citoyen.notifier("Votre échange n°" + echange.getId() + " a été refusé : "
                        + echange.getMotifRefus());
            }
            return echange;
        }

        // Débit sécurisé : jamais de solde négatif (PortefeuilleEP refuse sinon).
        citoyen.getPortefeuille().debiter(echange.getCoutEP(),
                "Échange n°" + echange.getId() + " – " + recompense.getNom());
        recompense.decrementerStock();
        echange.setStatut(Echange.STATUT_VALIDE);
        citoyen.notifier("Échange validé : « " + recompense.getNom() + " » (-" + echange.getCoutEP()
                + " EP). Nouveau solde : " + citoyen.getPortefeuille().getSolde() + " EP.");
        return echange;
    }

    // ==================== Solde et historique ====================

    public int getSolde(Citoyen citoyen) {
        return citoyen == null ? 0 : citoyen.getPortefeuille().getSolde();
    }

    /** Historique des transactions du citoyen, la plus récente en premier. */
    public ArrayList<TransactionEP> getHistoriqueTransactions(Citoyen citoyen) {
        ArrayList<TransactionEP> res = new ArrayList<>();
        if (citoyen == null) {
            return res;
        }
        ArrayList<TransactionEP> toutes = citoyen.getPortefeuille().getTransactions();
        for (int i = toutes.size() - 1; i >= 0; i--) {
            res.add(toutes.get(i));
        }
        return res;
    }

    /** Échanges (validés ou refusés) du citoyen, le plus récent en premier. */
    public ArrayList<Echange> getEchangesDuCitoyen(Citoyen citoyen) {
        ArrayList<Echange> res = new ArrayList<>();
        for (int i = echanges.size() - 1; i >= 0; i--) {
            if (echanges.get(i).getCitoyen() == citoyen) {
                res.add(echanges.get(i));
            }
        }
        return res;
    }
}