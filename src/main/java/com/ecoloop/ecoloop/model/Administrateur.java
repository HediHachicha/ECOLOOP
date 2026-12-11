package com.ecoloop.ecoloop.model;

import java.time.LocalDate;

public class Administrateur extends Employe {

    private String fonction;

    public Administrateur() {
        super();
        setRole(ROLE_ADMIN);
    }

    public Administrateur(int id, String nom, String prenom, String email, String motDePasse,
                          String telephone, String matricule, String departement,
                          LocalDate dateEmbauche, String fonction) {
        super(id, nom, prenom, email, motDePasse, telephone, ROLE_ADMIN,
                matricule, departement, dateEmbauche);
        this.fonction = fonction;
    }

    public String getFonction() { return fonction; }
    public void setFonction(String fonction) { this.fonction = fonction; }
}