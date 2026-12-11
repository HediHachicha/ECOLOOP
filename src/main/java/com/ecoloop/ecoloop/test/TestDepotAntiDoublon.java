package com.ecoloop.ecoloop.test;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Depot;
import com.ecoloop.ecoloop.model.LigneDepot;
import com.ecoloop.ecoloop.model.PointCollecte;
import com.ecoloop.ecoloop.model.TypeDechet;
import com.ecoloop.ecoloop.service.DepotDemoData;
import com.ecoloop.ecoloop.service.DepotService;

import java.util.ArrayList;

/** Test simple : règle anti-doublon et contrôles de conformité des dépôts. */
public class TestDepotAntiDoublon {

    public static void main(String[] args) {
        DepotDemoData.creerComptesDeTest();
        DepotService service = DepotDemoData.creerService();
        Citoyen citoyen = DepotDemoData.trouverCitoyenParEmail("citoyen@ecoloop.tn");
        AgentMunicipal agent = DepotDemoData.trouverAgentDeTest();

        ArrayList<PointCollecte> actifs = service.getPointsActifs();
        PointCollecte lac = actifs.get(0);
        PointCollecte carthage = actifs.get(2);
        ArrayList<TypeDechet> types = service.getTypesDechet();
        TypeDechet plastique = types.get(0);
        TypeDechet verre = types.get(2);

        // Test 1 : dépôt conforme (2,5 kg de plastique = 25 EP)
        ArrayList<LigneDepot> lignes = new ArrayList<>();
        lignes.add(new LigneDepot(1, plastique, 2.5));
        Depot depot = service.enregistrerDepot(citoyen, agent, lac, lignes);
        verifier("Dépôt conforme : statut VALIDE", Depot.STATUT_VALIDE.equals(depot.getStatut()));
        verifier("Total EP = 25", depot.getTotalEP() == 25);
        verifier("dejaCredite = true", depot.isDejaCredite());

        // Test 2 : anti-doublon (on traite le même dépôt une 2ème fois)
        boolean deuxieme = service.traiterDepot(depot);
        verifier("2ème traitement du même dépôt refusé", !deuxieme);
        verifier("Total EP inchangé après 2ème traitement", depot.getTotalEP() == 25);

        // Test 3 : type non accepté (le point Carthage n'accepte pas le verre)
        ArrayList<LigneDepot> lignesVerre = new ArrayList<>();
        lignesVerre.add(new LigneDepot(1, verre, 3));
        Depot refuse1 = service.enregistrerDepot(citoyen, agent, carthage, lignesVerre);
        verifier("Type non accepté : statut REFUSE", Depot.STATUT_REFUSE.equals(refuse1.getStatut()));

        // Test 4 : poids trop élevé (500 kg)
        ArrayList<LigneDepot> lignesLourdes = new ArrayList<>();
        lignesLourdes.add(new LigneDepot(1, plastique, 500));
        Depot refuse2 = service.enregistrerDepot(citoyen, agent, lac, lignesLourdes);
        verifier("Poids trop élevé : statut REFUSE", Depot.STATUT_REFUSE.equals(refuse2.getStatut()));

        // Test 5 : statistiques
        verifier("1 seul dépôt validé", service.getNombreDepotsValides() == 1);
        verifier("EP distribués = 25", service.getTotalEPDistribues() == 25);
    }

    private static void verifier(String description, boolean condition) {
        System.out.println((condition ? "[OK]     " : "[ECHEC]  ") + description);
    }
}