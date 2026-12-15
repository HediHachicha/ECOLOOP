package com.ecoloop.ecoloop.model;

import java.util.ArrayList;
import java.util.List;

/** Point de collecte où les citoyens déposent leurs déchets recyclables. */
public class PointCollecte {

    private int id;
    private String nom;
    private String adresse;
    private String ville;
    private boolean actif;
    private final ArrayList<TypeDechet> typesAcceptes = new ArrayList<>();

    public PointCollecte(int id, String nom, String adresse, String ville, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.adresse = adresse;
        this.ville = ville;
        this.actif = actif;
    }

    /** Ajoute un type de déchet accepté par ce point (sans doublon). */
    public void ajouterTypeAccepte(TypeDechet type) {
        if (type != null && !accepteTypeSansVerifierActif(type)) {
            typesAcceptes.add(type);
        }
    }

    /** Un point accepte un type seulement s'il est actif ET que le type est dans sa liste. */
    public boolean accepteType(TypeDechet type) {
        return actif && accepteTypeSansVerifierActif(type);
    }

    private boolean accepteTypeSansVerifierActif(TypeDechet type) {
        if (type == null) {
            return false;
        }
        for (TypeDechet t : typesAcceptes) {
            if (t.getId() == type.getId()) {
                return true;
            }
        }
        return false;
    }

    /** Texte affiché dans le tableau : "Plastique, Verre". */
    public String getTypesAcceptesTexte() {
        StringBuilder sb = new StringBuilder();
        for (TypeDechet t : typesAcceptes) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(t.getNom());
        }
        return sb.toString();
    }

    /** Retire un type de déchet de la liste des types acceptés. */
    public void retirerTypeAccepte(int idType) {
        typesAcceptes.removeIf(t -> t.getId() == idType);
    }

    public List<TypeDechet> getTypesAcceptes() { return new ArrayList<>(typesAcceptes); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    @Override
    public String toString() { return nom + " (" + ville + ")"; }
}