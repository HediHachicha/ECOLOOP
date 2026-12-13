package com.ecoloop.ecoloop.test;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Depot;
import com.ecoloop.ecoloop.model.LigneDepot;
import com.ecoloop.ecoloop.model.PointCollecte;
import com.ecoloop.ecoloop.model.TypeDechet;
import com.ecoloop.ecoloop.service.DepotDemoData;
import com.ecoloop.ecoloop.service.DepotService;

import java.time.LocalDate;
import java.util.ArrayList;

/** Test console de la partie Dépôts : calcul des EP, refus et anti-doublon. */
public class TestDepotAntiDoublon {

    static int ok = 0, ko = 0;

    static void verifier(String nom, boolean condition) {
        if (condition) { ok++; System.out.println("OK      " + nom); }
        else { ko++; System.out.println("ECHEC   " + nom); }
    }

    public static void main(String[] args) {
        DepotService service = DepotDemoData.creerService();
        Citoyen citoyen = new Citoyen(1, "Ben Salah", "Amine", "amine@mail.tn", "1234",
                "20111222", "Rue du Lac", "Lac");
        AgentMunicipal agent = new AgentMunicipal(2, "Trabelsi", "Sami", "sami@mairie.tn", "1234",
                "55444333", "AG-01", "Collecte", LocalDate.now(), "Tunis");

        PointCollecte lac = service.getPointsCollecte().get(0);
        PointCollecte ariana = service.getPointsCollecte().get(1);
        PointCollecte ferme = service.getPointsCollecte().get(3);
        TypeDechet plastique = service.getTypesDechet().get(0);
        TypeDechet verre = service.getTypesDechet().get(2);
        TypeDechet metal = service.getTypesDechet().get(3);

        // 1. Dépôt valide : 2 kg plastique (10 EP/kg) + 1.5 kg verre (4 EP/kg) = 26 EP
        ArrayList<LigneDepot> l1 = new ArrayList<>();
        l1.add(new LigneDepot(1, plastique, 2));
        l1.add(new LigneDepot(2, verre, 1.5));
        Depot d1 = service.enregistrerDepot(citoyen, agent, lac, l1);
        verifier("Depot valide -> statut VALIDE", Depot.STATUT_VALIDE.equals(d1.getStatut()));
        verifier("Depot valide -> total 26 EP", d1.getTotalEP() == 26);
        verifier("Depot valide -> dejaCredite = true", d1.isDejaCredite());
        verifier("Depot valide -> solde du citoyen = 26", citoyen.getPortefeuille().getSolde() == 26);

        // 2. Anti-doublon : retraiter le même dépôt ne fait rien
        boolean encore = service.traiterDepot(d1);
        verifier("Anti-doublon -> retraitement renvoie false", !encore);
        verifier("Anti-doublon -> total inchange (26)", d1.getTotalEP() == 26);
        verifier("Anti-doublon -> solde toujours 26 (pas de double credit)",
                citoyen.getPortefeuille().getSolde() == 26);

        // 3. Type non accepté (Ariana n'accepte pas le métal)
        ArrayList<LigneDepot> l3 = new ArrayList<>();
        l3.add(new LigneDepot(1, metal, 1));
        Depot d3 = service.enregistrerDepot(citoyen, agent, ariana, l3);
        verifier("Type non accepte -> REFUSE", Depot.STATUT_REFUSE.equals(d3.getStatut()));
        verifier("Type non accepte -> motif renseigne", d3.getMotifRefus() != null);
        verifier("Depot refuse -> solde inchange (26)", citoyen.getPortefeuille().getSolde() == 26);

        // 4. Point inactif
        ArrayList<LigneDepot> l4 = new ArrayList<>();
        l4.add(new LigneDepot(1, plastique, 1));
        Depot d4 = service.enregistrerDepot(citoyen, agent, ferme, l4);
        verifier("Point inactif -> REFUSE", Depot.STATUT_REFUSE.equals(d4.getStatut()));

        // 5. Poids négatif, trop grand, dépôt vide
        ArrayList<LigneDepot> l5 = new ArrayList<>();
        l5.add(new LigneDepot(1, plastique, -3));
        verifier("Poids negatif -> REFUSE",
                Depot.STATUT_REFUSE.equals(service.enregistrerDepot(citoyen, agent, lac, l5).getStatut()));
        ArrayList<LigneDepot> l6 = new ArrayList<>();
        l6.add(new LigneDepot(1, plastique, 500));
        verifier("Poids trop grand -> REFUSE",
                Depot.STATUT_REFUSE.equals(service.enregistrerDepot(citoyen, agent, lac, l6).getStatut()));
        verifier("Depot vide -> REFUSE",
                Depot.STATUT_REFUSE.equals(service.enregistrerDepot(citoyen, agent, lac, new ArrayList<>()).getStatut()));

        // 6. Deuxième dépôt valide : les points s'additionnent (26 + 3 kg de papier x 5 = 41)
        ArrayList<LigneDepot> l7 = new ArrayList<>();
        l7.add(new LigneDepot(1, service.getTypesDechet().get(1), 3));
        Depot d7 = service.enregistrerDepot(citoyen, agent, lac, l7);
        verifier("Deuxieme depot -> 15 EP", d7.getTotalEP() == 15);
        verifier("Deuxieme depot -> solde cumule = 41", citoyen.getPortefeuille().getSolde() == 41);

        // 7. Recherche de points
        verifier("Recherche ville 'tunis' -> 1 point", service.rechercherPointsParVille("tunis").size() == 1);
        verifier("Points actifs -> 3", service.getPointsActifs().size() == 3);

        System.out.println("\nResultat : " + ok + " OK, " + ko + " echec(s)");
        if (ko > 0) {
            System.exit(1);
        }
    }
}