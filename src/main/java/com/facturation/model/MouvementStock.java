package com.facturation.model;

import java.time.LocalDateTime;

public class MouvementStock {

    public enum TypeMouvement {
        ENTREE,
        SORTIE,
        CORRECTION,
        RETOUR
    }

    private int id;
    private Produit produit;
    private TypeMouvement type;
    private int quantite;
    private int stockAvant;
    private int stockApres;
    private String motif;
    private Utilisateur utilisateur;
    private LocalDateTime dateMouvement;
    private Integer factureId;
    private Double prixAchat; // rempli uniquement pour les ENTREE

    // constructeur simple (utilise par les SORTIE issues d'une vente, sans prix d'achat)
    public MouvementStock(Produit produit, TypeMouvement type, int quantite,
                          int stockAvant, int stockApres, String motif,
                          Utilisateur utilisateur) {
        this(produit, type, quantite, stockAvant, stockApres, motif, utilisateur, null);
    }

    // constructeur complet (utilise pour les ENTREE avec prix d'achat)
    public MouvementStock(Produit produit, TypeMouvement type, int quantite,
                          int stockAvant, int stockApres, String motif,
                          Utilisateur utilisateur, Double prixAchat) {
        this.produit = produit;
        this.type = type;
        this.quantite = quantite;
        this.stockAvant = stockAvant;
        this.stockApres = stockApres;
        this.motif = motif;
        this.utilisateur = utilisateur;
        this.dateMouvement = LocalDateTime.now();
        this.prixAchat = prixAchat;
    }

    // constructeur pour charger depuis la base de donnees
    public MouvementStock(int id, Produit produit, TypeMouvement type, int quantite,
                          int stockAvant, int stockApres, String motif,
                          Utilisateur utilisateur, LocalDateTime dateMouvement,
                          Integer factureId, Double prixAchat) {
        this.id = id;
        this.produit = produit;
        this.type = type;
        this.quantite = quantite;
        this.stockAvant = stockAvant;
        this.stockApres = stockApres;
        this.motif = motif;
        this.utilisateur = utilisateur;
        this.dateMouvement = dateMouvement;
        this.factureId = factureId;
        this.prixAchat = prixAchat;
    }

    public int getId()                        { return id; }
    public Produit getProduit()               { return produit; }
    public TypeMouvement getType()            { return type; }
    public int getQuantite()                  { return quantite; }
    public int getStockAvant()                { return stockAvant; }
    public int getStockApres()                { return stockApres; }
    public String getMotif()                  { return motif; }
    public Utilisateur getUtilisateur()       { return utilisateur; }
    public LocalDateTime getDateMouvement()   { return dateMouvement; }
    public Integer getFactureId()             { return factureId; }
    public Double getPrixAchat()              { return prixAchat; }

    public void setId(int id)                   { this.id = id; }
    public void setFactureId(Integer factureId) { this.factureId = factureId; }

    @Override
    public String toString() {
        return type + " | " + produit.getNom() + " | " + quantite;
    }
}