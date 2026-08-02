package com.facturation.model;

public class Utilisateur {

    // Les deux rôles possibles dans l'application
    public enum Role {
        ADMIN,    // peut tout faire
        CAISSIER  // peut uniquement encaisser
    }

    private int id;
    private String nom;
    private String login;
    private String motDePasse;
    private Role role;

    public Utilisateur(String nom, String login, String motDePasse, Role role) {
        this.nom = nom;
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public Utilisateur(int id, String nom, String login, String motDePasse, Role role) {
        this.id = id;
        this.nom = nom;
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    // Vérification rapide du rôle
    public boolean isAdmin() {
        return this.role == Role.ADMIN;
    }

    public boolean isCaissier() {
        return this.role == Role.CAISSIER;
    }

    // Getters
    public int getId()              { return id; }
    public String getNom()          { return nom; }
    public String getLogin()        { return login; }
    public String getMotDePasse()   { return motDePasse; }
    public Role getRole()           { return role; }

    // Setters
    public void setId(int id)                   { this.id = id; }
    public void setNom(String nom)              { this.nom = nom; }
    public void setLogin(String login)          { this.login = login; }
    public void setMotDePasse(String mdp)       { this.motDePasse = mdp; }
    public void setRole(Role role)              { this.role = role; }

    @Override
    public String toString() {
        return nom + " (" + role + ")";
    }
}
