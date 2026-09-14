package com.facturation.model;

public class Produit {

    public enum Categorie {
        ALIMENTAIRE,
        BOISSON,
        MENAGER,
        COSMETICS,
        DIVERS
    }

    public enum Unite {
        PIECE,
        SACHET,
        KG,
        SAC,
        CARTON
    }

    private int id;
    private String nom;
    private double prix;        // prix de vente en rayon
    private Unite unite;
    private Categorie categorie;
    private int stockActuel;
    private int stockMinimum;
    private String codeBarre;
    private double prixAchat;   // dernier prix d'achat connu

    public Produit(String nom, double prix, Unite unite, Categorie categorie,
                   int stockActuel, int stockMinimum) {
        this(nom, prix, unite, categorie, stockActuel, stockMinimum, null, 0);
    }

    public Produit(String nom, double prix, Unite unite, Categorie categorie,
                   int stockActuel, int stockMinimum, String codeBarre) {
        this(nom, prix, unite, categorie, stockActuel, stockMinimum, codeBarre, 0);
    }

    public Produit(String nom, double prix, Unite unite, Categorie categorie,
                   int stockActuel, int stockMinimum, String codeBarre, double prixAchat) {
        this.nom = nom;
        this.prix = prix;
        this.unite = unite;
        this.categorie = categorie;
        this.stockActuel = stockActuel;
        this.stockMinimum = stockMinimum;
        this.codeBarre = codeBarre;
        this.prixAchat = prixAchat;
    }

    // constructeur pour un produit venant de la base (avec id)
    public Produit(int id, String nom, double prix, Unite unite, Categorie categorie,
                   int stockActuel, int stockMinimum, String codeBarre, double prixAchat) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.unite = unite;
        this.categorie = categorie;
        this.stockActuel = stockActuel;
        this.stockMinimum = stockMinimum;
        this.codeBarre = codeBarre;
        this.prixAchat = prixAchat;
    }

    public boolean isStockBas() {
        return stockActuel <= stockMinimum;
    }

    public boolean isRupture() {
        return stockActuel <= 0;
    }

    public int reduireStock(int quantiteVendue) {
        this.stockActuel -= quantiteVendue;
        return stockActuel;
    }

    public boolean hasCodeBarre() {
        return codeBarre != null && !codeBarre.isBlank();
    }

    public boolean hasPrixAchat() {
        return prixAchat > 0;
    }

    // marge unitaire = prix de vente - prix d'achat
    public double getMarge() {
        return prix - prixAchat;
    }

    public int getId()                  { return id; }
    public String getNom()              { return nom; }
    public double getPrix()             { return prix; }
    public Unite getUnite()             { return unite; }
    public Categorie getCategorie()     { return categorie; }
    public int getStockActuel()         { return stockActuel; }
    public int getStockMinimum()        { return stockMinimum; }
    public String getCodeBarre()        { return codeBarre; }
    public double getPrixAchat()        { return prixAchat; }

    public void setId(int id)                       { this.id = id; }
    public void setNom(String nom)                  { this.nom = nom; }
    public void setPrix(double prix)                { this.prix = prix; }
    public void setUnite(Unite unite)               { this.unite = unite; }
    public void setCategorie(Categorie categorie)   { this.categorie = categorie; }
    public void setStockActuel(int stockActuel)     { this.stockActuel = stockActuel; }
    public void setStockMinimum(int min)            { this.stockMinimum = min; }
    public void setCodeBarre(String codeBarre)      { this.codeBarre = codeBarre; }
    public void setPrixAchat(double prixAchat)      { this.prixAchat = prixAchat; }

    @Override
    public String toString() {
        return nom + " - " + prix + " FCFA/" + unite;
    }
}