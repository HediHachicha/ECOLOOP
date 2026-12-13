package com.ecoloop.ecoloop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Un signalement de déchet abandonné, créé par un citoyen.
 * Cycle de vie : EN_ATTENTE -> PRIS_EN_CHARGE -> EN_COURS -> RESOLU (ou REJETE).
 */
public class Signalement {

    // Statuts : constantes String (pas d'enum, choix de l'équipe)
    public static final String EN_ATTENTE = "EN_ATTENTE";
    public static final String PRIS_EN_CHARGE = "PRIS_EN_CHARGE";
    public static final String EN_COURS = "EN_COURS";
    public static final String RESOLU = "RESOLU";
    public static final String REJETE = "REJETE";

    // MM = mois, mm = minutes ; yyyy = année (jamais YYYY)
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Compteur partagé par tous les signalements : génère les identifiants
    private static int compteur = 0;

    // Pas de setter pour id, dateCreation, citoyen, categorie : ils ne changent jamais
    private final int id;
    private String description;
    private String localisation;
    private String photo;                    // chemin de l'image, optionnel
    private final LocalDateTime dateCreation;
    private String statut;
    private final Citoyen citoyen;           // association : qui a signalé
    private final TypeDechet categorie;      // association : quel type de déchet

    public Signalement(String description, String localisation, TypeDechet categorie, Citoyen citoyen) {
        compteur++;
        this.id = compteur;
        setDescription(description);         // le contrôle du setter s'applique dès la création
        setLocalisation(localisation);
        this.categorie = categorie;
        this.citoyen = citoyen;
        this.photo = null;
        this.dateCreation = LocalDateTime.now();
        this.statut = EN_ATTENTE;            // un signalement commence toujours en attente
    }

    // ------------------------------------------------------------------------
    // GETTERS
    // ------------------------------------------------------------------------
    public int getId()                     { return id; }
    public String getDescription()         { return description; }
    public String getLocalisation()        { return localisation; }
    public String getPhoto()               { return photo; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public String getStatut()              { return statut; }
    public Citoyen getCitoyen()            { return citoyen; }
    public TypeDechet getCategorie()       { return categorie; }

    // ------------------------------------------------------------------------
    // SETTERS AVEC CONTRÔLE
    // ------------------------------------------------------------------------
    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            System.out.println("Description invalide : valeur par défaut retenue.");
            this.description = "Non précisée";
        } else {
            this.description = description.trim();
        }
    }

    public void setLocalisation(String localisation) {
        if (localisation == null || localisation.trim().isEmpty()) {
            System.out.println("Localisation invalide : valeur par défaut retenue.");
            this.localisation = "Non précisée";
        } else {
            this.localisation = localisation.trim();
        }
    }

    public void setPhoto(String photo) { this.photo = photo; }

    // ------------------------------------------------------------------------
    // GESTION DU STATUT
    // ------------------------------------------------------------------------

    /** Vrai si la chaîne est l'un des cinq statuts connus. */
    public static boolean estStatutValide(String s) {
        return EN_ATTENTE.equals(s) || PRIS_EN_CHARGE.equals(s) || EN_COURS.equals(s)
                || RESOLU.equals(s) || REJETE.equals(s);
    }

    /** Un signalement résolu ou rejeté est clos : son statut ne change plus. */
    public boolean estClos() {
        return RESOLU.equals(statut) || REJETE.equals(statut);
    }

    /** Retourne true si le changement a été accepté, false sinon (avec message). */
    public boolean changerStatut(String nouveauStatut) {
        if (!estStatutValide(nouveauStatut)) {
            System.out.println("Statut invalide : " + nouveauStatut);
            return false;
        }
        if (estClos()) {
            System.out.println("Ce signalement est déjà clos.");
            return false;
        }
        this.statut = nouveauStatut;
        return true;
    }

    // ------------------------------------------------------------------------
    // equals() / hashCode() : même id = même signalement
    // ------------------------------------------------------------------------
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Signalement)) return false;
        Signalement autre = (Signalement) o;
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    // ------------------------------------------------------------------------
    // toString()
    // ------------------------------------------------------------------------
    @Override
    public String toString() {
        return "Signalement n°" + id + " [" + statut + "] " + categorie.getNom()
                + " - " + description + " - " + localisation
                + " - par " + citoyen.getNomComplet()
                + " - le " + dateCreation.format(FORMAT);
    }
}