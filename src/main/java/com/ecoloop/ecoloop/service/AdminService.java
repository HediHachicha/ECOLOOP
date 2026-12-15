package com.ecoloop.ecoloop.service;

import com.ecoloop.ecoloop.model.*;

import java.time.LocalDate;
import java.util.ArrayList;

public class AdminService {

    private final AuthService authService;
    private final RecompenseService recompenseService;
    private final SignalementService signalementService = new SignalementService();

    private static final ArrayList<TypeDechet> typesDechet = new ArrayList<>();
    private static final ArrayList<PointCollecte> pointsCollecte = new ArrayList<>();
    private static final DepotService depotServicePartage;

    private static int prochainIdType = 1;
    private static int prochainIdPoint = 1;

    static {
        // Chargement des données initiales de démo dans les ArrayList partagées
        DepotService demo = DepotDemoData.creerService();
        typesDechet.addAll(demo.getTypesDechet());
        pointsCollecte.addAll(demo.getPointsCollecte());

        for (TypeDechet t : typesDechet) {
            if (t.getId() >= prochainIdType) {
                prochainIdType = t.getId() + 1;
            }
        }
        for (PointCollecte p : pointsCollecte) {
            if (p.getId() >= prochainIdPoint) {
                prochainIdPoint = p.getId() + 1;
            }
        }

        // DepotService partage directement les mêmes ArrayList que AdminService
        depotServicePartage = new DepotService(pointsCollecte, typesDechet);
    }

    public AdminService() {
        this.authService = new AuthService();
        this.recompenseService = new RecompenseService();
    }
    // Permet à Main et DepotController d'utiliser exactement le même DepotService partagé.
    public static DepotService getDepotServicePartage() {return depotServicePartage;}

    // ==================== GESTION DES UTILISATEURS ==================== //

    public AgentMunicipal ajouterAgentMunicipal(String nom, String prenom, String email,
                                                String motDePasse, String telephone,
                                                String matricule, String departement,
                                                String zoneAffectation) {
        if (nom == null || prenom == null  || email == null || motDePasse == null)
            return null;
        if (authService.emailExiste(email))
            return null;
        // id = 0 : AuthService.ajouterUtilisateur() attribue automatiquement le prochain ID
        AgentMunicipal agent = new AgentMunicipal(0, nom, prenom, email, motDePasse,
                telephone, matricule, departement, LocalDate.now(), zoneAffectation);
        authService.ajouterUtilisateur(agent);
        notifierUtilisateur(agent, "Votre compte Agent Municipal ECOLOOP a été créé.");
        return agent;
    }

    public ArrayList<Utilisateur> getTousLesUtilisateurs() {
        return authService.getUtilisateurs();
    }

    public void activerDesactiverCompte(Utilisateur utilisateur, boolean actif) {
        if (utilisateur == null) {
            return;
        }
        utilisateur.setActif(actif);
        String msg;
        if (actif)
            msg = "Votre compte ECOLOOP a été réactivé par un administrateur.";
        else
            msg = "Votre compte ECOLOOP a été désactivé par un administrateur.";
        notifierUtilisateur(utilisateur, msg);
    }

    private void notifierUtilisateur(Notifiable cible, String message) {
        cible.notifier(message);
    }

    public boolean supprimerUtilisateur(int idUtilisateur) {
        Utilisateur connecte = authService.getUtilisateurConnecte();
        if (connecte != null && connecte.getId() == idUtilisateur) {
            return false; // Empêche un administrateur de supprimer son propre compte connecté
        }
        return authService.getUtilisateurs().removeIf(u -> u.getId() == idUtilisateur);
    }

    // ==================== CATÉGORIES DE DÉCHETS & BARÈMES EP ==================== //

    public ArrayList<TypeDechet> getTousLesTypesDechet() {
        return typesDechet;
    }

    public TypeDechet ajouterTypeDechet(String nom, double tauxEpParKg) {
        if (nom == null || nom.isBlank() || tauxEpParKg <= 0) {
            return null;
        }
        String nomNettoye = nom.trim();
        for (TypeDechet t : typesDechet) {
            if (t.getNom().equalsIgnoreCase(nomNettoye)) {
                return null; // Évite les doublons de catégorie
            }
        }
        TypeDechet nouveau = new TypeDechet(prochainIdType++, nomNettoye, tauxEpParKg);
        typesDechet.add(nouveau);
        return nouveau;
    }

    public boolean modifierBaremeEP(TypeDechet typeDechet, double nouveauTaux) {
        if (typeDechet == null || nouveauTaux <= 0) {
            return false;
        }
        typeDechet.setTauxEpParKg(nouveauTaux);
        return true;
    }

    public boolean supprimerTypeDechet(int idType) {
        // On retire aussi le type des points de collecte qui l'acceptaient
        for (PointCollecte p : pointsCollecte) {
            p.retirerTypeAccepte(idType);
        }
        return typesDechet.removeIf(t -> t.getId() == idType);
    }

    // ==================== POINTS DE COLLECTE ==================== //

    public ArrayList<PointCollecte> getTousLesPointsCollecte() {
        return pointsCollecte;
    }

    public PointCollecte ajouterPointCollecte(String nom, String adresse, String ville) {
        if (nom == null || adresse == null || ville == null
                || nom.isBlank() || adresse.isBlank() || ville.isBlank()) {
            return null;
        }
        PointCollecte point = new PointCollecte(
                prochainIdPoint++, nom.trim(), adresse.trim(), ville.trim(), true);
        // Par défaut, un nouveau point accepte tous les types existants (modifiable ensuite)
        for (TypeDechet t : typesDechet) {
            point.ajouterTypeAccepte(t);
        }
        pointsCollecte.add(point);
        return point;
    }

    public boolean modifierPointCollecte(PointCollecte point, String nom, String adresse, String ville) {
        if (point == null || nom == null || adresse == null || ville == null
                || nom.isBlank() || adresse.isBlank() || ville.isBlank()) {
            return false;
        }
        point.setNom(nom.trim());
        point.setAdresse(adresse.trim());
        point.setVille(ville.trim());
        return true;
    }

    public void activerDesactiverPointCollecte(PointCollecte point) {
        if (point != null) {
            point.setActif(!point.isActif());
        }
    }

    public boolean associerTypeAuPoint(PointCollecte point, TypeDechet type) {
        if (point == null || type == null) {
            return false;
        }
        point.ajouterTypeAccepte(type);
        return true;
    }

    public boolean supprimerPointCollecte(int idPoint) {
        return pointsCollecte.removeIf(p -> p.getId() == idPoint);
    }

    // ==================== STATISTIQUES GLOBALES ==================== //

    public int getNombreTotalUtilisateurs() {
        return authService.getUtilisateurs().size();
    }

    public int getNombreUtilisateursParRole(String role) {
        int compteur = 0;
        ArrayList<Utilisateur> users = authService.getUtilisateurs();
        for (Utilisateur u : users) {
            if (role != null && role.equals(u.getRole())) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getNombreCitoyens() {
        return getNombreUtilisateursParRole(Utilisateur.ROLE_CITOYEN);
    }

    public int getNombreAgents() {
        return getNombreUtilisateursParRole(Utilisateur.ROLE_AGENT);
    }

    public int getNombreTypesDechet() {
        return typesDechet.size();
    }

    public int getNombrePointsCollecteActifs() {
        int compteur = 0;
        for (PointCollecte p : pointsCollecte) {
            if (p.isActif()) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getNombreDepotsValides() {
        int compteur = 0;
        for (Depot d : depotServicePartage.getTousLesDepots()) {
            if (Depot.STATUT_VALIDE.equals(d.getStatut())) {
                compteur++;
            }
        }
        return compteur;
    }

    public int getTotalEPDistribues() {
        int total = 0;
        for (Depot d : depotServicePartage.getTousLesDepots()) {
            if (Depot.STATUT_VALIDE.equals(d.getStatut())) {
                total += d.getTotalEP();
            }
        }
        total += getNombreSignalementsResolus() * InterventionService.EP_PAR_INTERVENTION;
        return total;
    }

    public int getNombreSignalementsResolus() {
        int compteur = 0;
        for (Signalement s : signalementService.getTousLesSignalements()) {
            if (Signalement.RESOLU.equals(s.getStatut())) {
                compteur++;
            }
        }
        return compteur;
    }
    // ==================== 4. CATALOGUE RÉCOMPENSES ==================== //

    public ArrayList<Recompense> getToutesLesRecompenses() {
        return recompenseService.getCatalogue();
    }

    public Recompense ajouterRecompense(String nom, String description, int coutEP, int stock) {
        return recompenseService.ajouterRecompense(nom, description, coutEP, stock);
    }

    public boolean mettreAJourStockRecompense(Recompense recompense, int nouveauStock) {
        return recompenseService.modifierStock(recompense, nouveauStock);
    }

    public boolean supprimerRecompense(int idRecompense) {
        return recompenseService.supprimerRecompense(idRecompense);
    }
}