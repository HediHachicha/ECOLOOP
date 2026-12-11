package com.ecoloop.ecoloop.model;

import java.time.LocalDate;

public abstract class Employe extends Utilisateur {

    private String matricule;
    private String departement;
    private LocalDate dateEmbauche;

    public Employe() {
        super();
    }

    public Employe(int id, String nom, String prenom, String email, String motDePasse,
                   String telephone, String role, String matricule,
                   String departement, LocalDate dateEmbauche) {
        super(id, nom, prenom, email, motDePasse, telephone, role);
        this.matricule = matricule;
        this.departement = departement;
        this.dateEmbauche = dateEmbauche;
    }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getDepartement() { return departement; }
    public void setDepartement(String departement) { this.departement = departement; }

    public LocalDate getDateEmbauche() { return dateEmbauche; }
    public void setDateEmbauche(LocalDate dateEmbauche) { this.dateEmbauche = dateEmbauche; }
}