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
        PIECE,     // 1 bouteille, 1 savon
        SACHET,    // eau, sucre
        KG,        // riz, sucre vrac
        SAC,       // sac de riz
        CARTON     // boissons en gros
    }

    private int id;
    private String nom;
    private double prix;
    private Unite unite;
    private Categorie categorie;
    private int stockActuel;
    private int stockMinimum;

//constructeur pour creer un nouveau produit sans id
    public Produit (String nom, double prix, Unite unite, Categorie categorie, int stockActuel, int stockMinimum){
        this.nom= nom;
        this.prix = prix;
        this.unite = unite;
        this.categorie=categorie;
        this.stockActuel=stockActuel;
        this.stockMinimum=stockMinimum;
    }

// constructeur pour un produit venant de la base (avec id)
    public Produit (int id, String nom, double prix, Unite unite, Categorie categorie, int stockActuel, int stockMinimum){
        this.id = id;
        this.nom = nom;
        this.prix = prix;
        this.unite = unite;
        this.categorie=categorie;
        this.stockActuel=stockActuel;
        this.stockMinimum=stockMinimum;
    }

    //verifier si le stock est bas
    public boolean isStockBas() {
        return stockActuel<=stockMinimum;
    }
    // reduire le stock au fur et a mesure que l'on vend
    public int reduireStock(int quantiteVendue){
        this.stockActuel -= quantiteVendue;
        return stockActuel;
    }

    //getters
    public int getId() { return id;}
    public String getNom() { return nom;}
    public double getPrix() { return prix;}
    public Unite getUnite() { return unite;}
    public Categorie getCategorie() { return categorie;}
    public int getStockActuel()         { return stockActuel; }
    public int getStockMinimum()        { return stockMinimum; }

    //setters
    public void setId(int id) { this.id=id;}
    public void setNom(String nom) { this.nom=nom;}
    public void setPrix(double prix) { this.prix=prix;}
    public void setUnite(Unite unite) { this.unite=unite;}
    public void setCategorie(Categorie categorie) { this.categorie=categorie;}
    public void setStockActuel(int stockActuel) { this.stockActuel=stockActuel;}
    public void setStockMinimum(int min) { this.stockMinimum=min;}

    @Override
    public String toString() {
        return nom + " - " + prix + " FCFA/" + unite;
    }


}