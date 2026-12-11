package com.ecoloop.ecoloop.model;

import com.ecoloop.ecoloop.service.Notifiable;
import java.util.ArrayList;
import java.util.Objects;

public abstract class Utilisateur implements Notifiable {

    // Constantes de rôles
    public static final String ROLE_CITOYEN = "CITOYEN";
    public static final String ROLE_AGENT = "AGENT";
    public static final String ROLE_ADMIN = "ADMIN";

    // Constantes de statut du compte
    public static final String STATUT_ACTIF = "ACTIF";
    public static final String STATUT_DESACTIVE = "DESACTIVE";

    protected int id;
    protected String nom;
    protected String prenom;
    protected String email;
    protected String motDePasse;
    protected String telephone;
    protected String role;
    protected String statut;
    protected ArrayList<String> notifications;

    public Utilisateur() {
        this.statut = STATUT_ACTIF;
        this.notifications = new ArrayList<>();
    }

    public Utilisateur(int id, String nom, String prenom, String email,
                       String motDePasse, String telephone, String role) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.telephone = telephone;
        this.role = role;
        this.statut = STATUT_ACTIF;
        this.notifications = new ArrayList<>();
    }

    @Override
    public void notifier(String message) {
        if (message != null && !message.isBlank()) {
            this.notifications.add(message);
        }
    }

    public boolean isActif() {
        return STATUT_ACTIF.equals(this.statut);
    }

    public void setActif(boolean actif) {
        if (actif) {
            this.statut = STATUT_ACTIF;
        } else {
            this.statut = STATUT_DESACTIVE;
        }
    }

    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public ArrayList<String> getNotifications() { return notifications; }
    public void setNotifications(ArrayList<String> notifications) { this.notifications = notifications; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilisateur that)) return false;
        return id == that.id && Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + role + " - " + statut + ")";
    }
}