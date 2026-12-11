package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.AgentMunicipal;
import com.ecoloop.ecoloop.model.Citoyen;
import com.ecoloop.ecoloop.model.Depot;
import com.ecoloop.ecoloop.model.LigneDepot;
import com.ecoloop.ecoloop.model.PointCollecte;
import com.ecoloop.ecoloop.model.TypeDechet;

import java.util.ArrayList;
import java.util.List;

/**
 * Service métier des dépôts : enregistrement, calcul des Eco Points,
 * contrôle de conformité (Verifiable) et sécurité anti-doublon (dejaCredite).
 *
 * Les listes de points de collecte et de types de déchets peuvent être PARTAGÉES
 * avec AdminService (Hedi) : on passe les mêmes listes aux deux constructeurs.
 */
public class DepotService {

    private final ArrayList<PointCollecte> pointsCollecte;
    private final ArrayList<TypeDechet> typesDechet;
    private final ArrayList<Depot> depots = new ArrayList<>();
    private int prochainIdDepot = 1;

    public DepotService() {
        this(new ArrayList<>(), new ArrayList<>());
    }

    public DepotService(ArrayList<PointCollecte> pointsCollecte, ArrayList<TypeDechet> typesDechet) {
        this.pointsCollecte = pointsCollecte;
        this.typesDechet = typesDechet;
    }

    // ------------------------------------------------------------------
    //  Enregistrement et traitement d'un dépôt
    // ------------------------------------------------------------------

    /**
     * Crée le dépôt, ajoute ses lignes, puis le traite (contrôle + crédit des EP).
     * @return le dépôt, avec son statut final (VALIDE ou REFUSE)
     */
    public Depot enregistrerDepot(Citoyen citoyen, AgentMunicipal agent,
                                               PointCollecte point, ArrayList<LigneDepot> lignes) {
        Depot depot = new Depot(prochainIdDepot++, citoyen, agent, point);
        if (lignes != null) {
            for (LigneDepot l : lignes) {
                depot.ajouterLigne(l.getType(), l.getPoidsKg());
            }
        }
        depots.add(depot);
        traiterDepot(depot);
        return depot;
    }

    /**
     * Contrôle le dépôt puis crédite le citoyen UNE SEULE FOIS.
     * @return true si le dépôt vient d'être validé et crédité ; false s'il est refusé
     *         ou s'il avait déjà été traité (anti-doublon).
     */
    public boolean traiterDepot(Depot depot) {
        if (depot == null) {
            throw new IllegalArgumentException("Dépôt null.");
        }
        // Anti-doublon : déjà crédité ou déjà traité => on ne refait rien.
        if (depot.isDejaCredite() || !Depot.STATUT_EN_ATTENTE.equals(depot.getStatut())) {
            return false;
        }

        if (!depot.verifierConformite()) {
            depot.setStatut(Depot.STATUT_REFUSE);
            if (depot.getCitoyen() != null) {
                depot.getCitoyen().notifier(
                        "Votre dépôt n°" + depot.getId() + " a été refusé : " + depot.getMotifRefus());
            }
            return false;
        }

        int total = depot.calculerTotalEP();
        // TODO (dès que Mariem Amri aura poussé PortefeuilleEP et qu'il sera ajouté dans Citoyen) :
        // depot.getCitoyen().getPortefeuille().crediter(total,
        //         "Dépôt n°" + depot.getId() + " – " + depot.getPointCollecte().getNom());
        depot.setDejaCredite(true);
        depot.setStatut(Depot.STATUT_VALIDE);

        depot.getCitoyen().notifier(
                "Votre dépôt n°" + depot.getId() + " est validé : +" + total + " Eco Points !");
        return true;
    }

    // ------------------------------------------------------------------
    //  Consultation
    // ------------------------------------------------------------------

    public ArrayList<PointCollecte> getPointsCollecte() { return new ArrayList<>(pointsCollecte); }

    public ArrayList<PointCollecte> getPointsActifs() {
        ArrayList<PointCollecte> res = new ArrayList<>();
        for (PointCollecte p : pointsCollecte) {
            if (p.isActif()) {
                res.add(p);
            }
        }
        return res;
    }

    /** Recherche par ville (insensible à la casse). Texte vide = tous les points. */
    public ArrayList<PointCollecte> rechercherPointsParVille(String ville) {
        ArrayList<PointCollecte> res = new ArrayList<>();
        String v = (ville == null) ? "" : ville.trim().toLowerCase();
        for (PointCollecte p : pointsCollecte) {
            if (v.isEmpty() || p.getVille().toLowerCase().contains(v)) {
                res.add(p);
            }
        }
        return res;
    }

    public ArrayList<TypeDechet> getTypesDechet() { return new ArrayList<>(typesDechet); }

    public ArrayList<Depot> getTousLesDepots() { return new ArrayList<>(depots); }

    public ArrayList<Depot> getDepotsDuCitoyen(Citoyen citoyen) {
        ArrayList<Depot> res = new ArrayList<>();
        for (Depot d : depots) {
            if (d.getCitoyen() == citoyen) {
                res.add(d);
            }
        }
        return res;
    }

    public ArrayList<Depot> getDepotsDeAgent(AgentMunicipal agent) {
        ArrayList<Depot> res = new ArrayList<>();
        for (Depot d : depots) {
            if (d.getAgent() == agent) {
                res.add(d);
            }
        }
        return res;
    }

    // ------------------------------------------------------------------
    //  Gestion des types de déchets et des points de collecte (pour l'admin)
    // ------------------------------------------------------------------

    public TypeDechet ajouterTypeDechet(String nom, double tauxEpParKg) {
        if (nom == null || nom.isBlank() || tauxEpParKg <= 0) {
            return null;
        }
        int id = 1;
        for (TypeDechet t : typesDechet) {
            if (t.getId() >= id) {
                id = t.getId() + 1;
            }
        }
        TypeDechet type = new TypeDechet(id, nom.trim(), tauxEpParKg);
        typesDechet.add(type);
        return type;
    }

    public boolean modifierTypeDechet(int id, String nom, double tauxEpParKg) {
        if (nom == null || nom.isBlank() || tauxEpParKg <= 0) {
            return false;
        }
        for (TypeDechet t : typesDechet) {
            if (t.getId() == id) {
                t.setNom(nom.trim());
                t.setTauxEpParKg(tauxEpParKg);
                return true;
            }
        }
        return false;
    }

    public boolean supprimerTypeDechet(int id) {
        return typesDechet.removeIf(t -> t.getId() == id);
    }

    public PointCollecte ajouterPointCollecte(String nom, String adresse, String ville, boolean actif) {
        if (nom == null || nom.isBlank() || ville == null || ville.isBlank()) {
            return null;
        }
        int id = 1;
        for (PointCollecte p : pointsCollecte) {
            if (p.getId() >= id) {
                id = p.getId() + 1;
            }
        }
        PointCollecte point = new PointCollecte(id, nom.trim(), adresse, ville.trim(), actif);
        pointsCollecte.add(point);
        return point;
    }

    public boolean modifierPointCollecte(int id, String nom, String adresse, String ville, boolean actif) {
        if (nom == null || nom.isBlank() || ville == null || ville.isBlank()) {
            return false;
        }
        for (PointCollecte p : pointsCollecte) {
            if (p.getId() == id) {
                p.setNom(nom.trim());
                p.setAdresse(adresse);
                p.setVille(ville.trim());
                p.setActif(actif);
                return true;
            }
        }
        return false;
    }

    public boolean supprimerPointCollecte(int id) {
        return pointsCollecte.removeIf(p -> p.getId() == id);
    }

    /** Indique qu'un point de collecte accepte un type de déchet. */
    public boolean ajouterTypeAuPoint(int idPoint, int idType) {
        PointCollecte point = null;
        TypeDechet type = null;
        for (PointCollecte p : pointsCollecte) {
            if (p.getId() == idPoint) {
                point = p;
            }
        }
        for (TypeDechet t : typesDechet) {
            if (t.getId() == idType) {
                type = t;
            }
        }
        if (point == null || type == null) {
            return false;
        }
        point.ajouterTypeAccepte(type);
        return true;
    }

    // ------------------------------------------------------------------
    //  Statistiques (pour le tableau de bord admin)
    // ------------------------------------------------------------------

    public int getNombreDepotsValides() {
        int nombre = 0;
        for (Depot d : depots) {
            if (Depot.STATUT_VALIDE.equals(d.getStatut())) {
                nombre++;
            }
        }
        return nombre;
    }

    public int getTotalEPDistribues() {
        int total = 0;
        for (Depot d : depots) {
            if (Depot.STATUT_VALIDE.equals(d.getStatut())) {
                total += d.getTotalEP();
            }
        }
        return total;
    }
}