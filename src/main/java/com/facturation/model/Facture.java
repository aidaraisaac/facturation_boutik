package com.facturation.model;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Facture {

    public enum Statut {
        EN_COURS,// la caissière est en train de saisir
        PAYEE      // client a payé, vente terminée
    }

    private int id;
    private LocalDateTime dateHeure;
    private List<LigneFacture> lignes;
    private Utilisateur caissier;
    private double montantRecu;
    private Statut statut;

    //constructeur: nouvelle facture vide
    public Facture(Utilisateur caissier){
        this.dateHeure = LocalDateTime.now();
        this.lignes = new ArrayList<LigneFacture>();
        this.caissier = caissier;
        this.statut = Statut.EN_COURS;
        this.montantRecu = 0;
    }

    //constructeur pour charger une facture depuis la bd
    public Facture(int id, LocalDateTime dateHeure, Utilisateur caissier, Statut statut, double montantRecu) {
        this.id = id;
        this.dateHeure = dateHeure;
        this.lignes = new ArrayList<>();
        this.caissier = caissier;
        this.statut = statut;
        this.montantRecu = montantRecu;
    }

    //ajouter une ligne a la facture
    public void ajouterLigne(LigneFacture ligne){
        lignes.add(ligne);
    }

    //supprimer ligne
    public void supprimerLigne(LigneFacture ligne){
        lignes.remove(ligne);
    }

    //total a payer
    public double getTotal(){
        double total = 0;
        for(LigneFacture ligne: lignes){
            total += ligne.getSousTotal();
        }
        return total;
    }

    //monnaie a rendre
    public double getMonnaie(){
        return montantRecu - getTotal();
    }

    //valider le paiement
    public boolean validerPaiement(double montantRecu) {
        if (montantRecu >= getTotal()) {
            this.montantRecu = montantRecu;
            this.statut = Statut.PAYEE;
            return true;
        }
        return false;
    }

    //date formattée pour l'affichage sur le recu
    public String getDateFormatee() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return dateHeure.format(formatter);
    }

    // getters
    public int getId()                      { return id; }
    public LocalDateTime getDateHeure()     { return dateHeure; }
    public List<LigneFacture> getLignes()   { return lignes; }
    public Utilisateur getCaissier()        { return caissier; }
    public double getMontantRecu()          { return montantRecu; }
    public Statut getStatut()               { return statut; }

    // setters
    public void setId(int id)                   { this.id = id; }
    public void setDateHeure(LocalDateTime d)   { this.dateHeure = d; }
    public void setCaissier(Utilisateur c)      { this.caissier = c; }
    public void setMontantRecu(double montant)  { this.montantRecu = montant; }
    public void setStatut(Statut statut)        { this.statut = statut; }

    @Override
    public String toString() {
        return String.format("Facture #%d | %s | Total: %.0f FCFA | Monnaie: %.0f FCFA",
                id, getDateFormatee(), getTotal(), getMonnaie());
    }
}
