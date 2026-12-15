package com.ecoloop.ecoloop.test;

import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Echange;
import com.ecoloop.ecoloop.model.PortefeuilleEP;
import com.ecoloop.ecoloop.model.Recompense;
import com.ecoloop.ecoloop.service.RecompenseService;

/** Test console de la partie Récompenses : solde jamais négatif, rupture de stock, historique. */
public class TestRecompenses {

    static int ok = 0, ko = 0;

    static void verifier(String nom, boolean condition) {
        if (condition) { ok++; System.out.println("OK      " + nom); }
        else { ko++; System.out.println("ECHEC   " + nom); }
    }

    public static void main(String[] args) {
        RecompenseService service = new RecompenseService();
        Citoyen citoyen = new Citoyen(1, "Ben Salah", "Amine", "amine@mail.tn", "1234",
                "20111222", "Rue du Lac", "Lac");
        Recompense sac = service.ajouterRecompense("Sac test", "test", 50, 20);    // 50 EP
        Recompense bon = service.ajouterRecompense("Bon test", "test", 200, 5);    // 200 EP

        // Portefeuille
        PortefeuilleEP p = citoyen.getPortefeuille();
        verifier("Solde initial = 0", p.getSolde() == 0);
        p.crediter(120, "Dépôt de test");
        verifier("Crédit de 120 EP", p.getSolde() == 120);
        try { p.debiter(500, "trop"); verifier("Débit > solde refusé", false); }
        catch (IllegalStateException e) { verifier("Débit > solde refusé", p.getSolde() == 120); }
        try { p.crediter(-5, "négatif"); verifier("Crédit négatif refusé", false); }
        catch (IllegalArgumentException e) { verifier("Crédit négatif refusé", true); }

        // Échange valide
        int stockAvant = sac.getStock();
        Echange e1 = service.demanderEchange(citoyen, sac);
        verifier("Échange valide (statut VALIDE)", Echange.STATUT_VALIDE.equals(e1.getStatut()));
        verifier("Solde débité (120 - 50 = 70)", p.getSolde() == 70);
        verifier("Stock décrémenté", sac.getStock() == stockAvant - 1);

        // Solde insuffisant
        Echange e2 = service.demanderEchange(citoyen, bon);
        verifier("Solde insuffisant : REFUSE", Echange.STATUT_REFUSE.equals(e2.getStatut()));
        verifier("Solde inchangé après refus", p.getSolde() == 70);
        verifier("Motif de refus renseigné", e2.getMotifRefus() != null);

        // Rupture de stock
        Recompense rare = service.ajouterRecompense("Objet rare", "Test rupture", 10, 1);
        service.demanderEchange(citoyen, rare);
        Echange e3 = service.demanderEchange(citoyen, rare);
        verifier("Rupture de stock : REFUSE", Echange.STATUT_REFUSE.equals(e3.getStatut()));
        verifier("Stock jamais négatif", rare.getStock() == 0);

        // Solde jamais négatif sur une série d'échanges
        for (int i = 0; i < 20; i++) service.demanderEchange(citoyen, sac);
        verifier("Solde jamais négatif", p.getSolde() >= 0);

        // Historique
        verifier("Historique non vide", !service.getHistoriqueTransactions(citoyen).isEmpty());
        verifier("Historique : plus récent en premier",
                service.getHistoriqueTransactions(citoyen).get(0).getId()
                        > service.getHistoriqueTransactions(citoyen).get(
                                service.getHistoriqueTransactions(citoyen).size() - 1).getId());
        verifier("Notifications reçues", !citoyen.getNotifications().isEmpty());

        System.out.println("\nRésultat : " + ok + " OK, " + ko + " échec(s).");
        if (ko > 0) System.exit(1);
    }
}