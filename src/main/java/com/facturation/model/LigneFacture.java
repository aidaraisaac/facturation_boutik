package com.facturation.model;

public class LigneFacture {

    private int id;
    private Produit produit;
    private double quantite;
    private double prixUnitaire;

    //constructeur principal
    public LigneFacture(Produit produit, double quantite) {
        this.produit = produit;
        this.quantite = quantite;
        this.prixUnitaire = produit.getPrix();
    }

    //constructeur pour charger depuis la bd
    public LigneFacture(int id, Produit produit, double quantite, double prixUnitaire) {
        this.id = id;
        this.produit = produit;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
    }

    //obtenir le sous total de chaque ligne
    public double getSousTotal() {
        return quantite * prixUnitaire;
    }

    //getters
    public int getId() {return id;}
    public Produit getProduit() {return produit;}
    public double getQuantite() {return quantite;}
    public double getPrixUnitaire() {return prixUnitaire;}

    //Setters
    public void setId(int id) {this.id = id;}
    public void setProduit(Produit produit) {this.produit = produit;}
    public void setQuantite(double quantite) {this.quantite = quantite;}
    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    @Override
    public String toString() {
        return String.format("%s x%.1f %s = %.0f FCFA",
                produit.getNom(),
                quantite,
                produit.getUnite(),
                getSousTotal());


}
}
