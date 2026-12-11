package com.ecoloop.ecoloop.model;

import java.time.LocalDate;

public class AgentMunicipal extends Employe {

    private String zoneAffectation;
    private boolean disponible;

    public AgentMunicipal() {
        super();
        setRole(ROLE_AGENT);
        this.disponible = true;
    }

    public AgentMunicipal(int id, String nom, String prenom, String email, String motDePasse,
                          String telephone, String matricule, String departement,
                          LocalDate dateEmbauche, String zoneAffectation) {
        super(id, nom, prenom, email, motDePasse, telephone, ROLE_AGENT,
                matricule, departement, dateEmbauche);
        this.zoneAffectation = zoneAffectation;
        this.disponible = true;
    }

    public String getZoneAffectation() { return zoneAffectation; }
    public void setZoneAffectation(String zoneAffectation) { this.zoneAffectation = zoneAffectation; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
}