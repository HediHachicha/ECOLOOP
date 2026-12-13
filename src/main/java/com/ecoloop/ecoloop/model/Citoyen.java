package com.ecoloop.ecoloop.model;

public class Citoyen extends Utilisateur {

    private String adresse;
    private String quartier;
    private final PortefeuilleEP portefeuille = new PortefeuilleEP();

    public Citoyen() {
        super();
        setRole(ROLE_CITOYEN);
    }

    public Citoyen(int id, String nom, String prenom, String email, String motDePasse,
                   String telephone, String adresse, String quartier) {
        super(id, nom, prenom, email, motDePasse, telephone, ROLE_CITOYEN);
        this.adresse = adresse;
        this.quartier = quartier;
    }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getQuartier() { return quartier; }
    public void setQuartier(String quartier) { this.quartier = quartier; }
    public PortefeuilleEP getPortefeuille() { return portefeuille; }
}