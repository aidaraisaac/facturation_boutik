package com.facturation.controller;

import com.facturation.database.MouvementStockDAO;
import com.facturation.database.ProduitDAO;
import com.facturation.model.MouvementStock;
import com.facturation.model.Produit;
import com.facturation.model.Utilisateur;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

public class FormulaireMouvementController implements Initializable {

    @FXML private ComboBox<Produit> champProduit;
    @FXML private ComboBox<MouvementStock.TypeMouvement> champType;
    @FXML private TextField champQuantite;
    @FXML private Label labelPrixAchat;
    @FXML private TextField champPrixAchat;
    @FXML private Label labelPrixVente;
    @FXML private TextField champPrixVente;
    @FXML private TextArea champMotif;
    @FXML private Label messageErreur;

    private ProduitDAO produitDAO = new ProduitDAO();
    private MouvementStockDAO mouvementStockDAO = new MouvementStockDAO();

    private Utilisateur utilisateurConnecte;
    private Runnable apresEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        champProduit.setItems(FXCollections.observableArrayList(produitDAO.getTous()));

        // SORTIE est exclue : elle est generee automatiquement par les ventes
        champType.setItems(FXCollections.observableArrayList(
                MouvementStock.TypeMouvement.ENTREE,
                MouvementStock.TypeMouvement.CORRECTION,
                MouvementStock.TypeMouvement.RETOUR
        ));

        afficherChampsPrix(false);

        // les champs de prix n'apparaissent que pour une reception (ENTREE)
        champType.valueProperty().addListener((obs, ancien, nouveau) ->
                afficherChampsPrix(nouveau == MouvementStock.TypeMouvement.ENTREE));

        // pre-remplir les prix avec les valeurs actuelles du produit choisi
        champProduit.valueProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau != null) {
                champPrixAchat.setText(String.valueOf(nouveau.getPrixAchat()));
                champPrixVente.setText(String.valueOf(nouveau.getPrix()));
            }
        });
    }

    private void afficherChampsPrix(boolean visible) {
        labelPrixAchat.setVisible(visible);
        labelPrixAchat.setManaged(visible);
        champPrixAchat.setVisible(visible);
        champPrixAchat.setManaged(visible);
        labelPrixVente.setVisible(visible);
        labelPrixVente.setManaged(visible);
        champPrixVente.setVisible(visible);
        champPrixVente.setManaged(visible);
    }

    public void initialiser(Utilisateur utilisateurConnecte, Runnable apresEnregistrement) {
        this.utilisateurConnecte = utilisateurConnecte;
        this.apresEnregistrement = apresEnregistrement;
    }

    @FXML
    private void enregistrer() {
        Produit produit = champProduit.getValue();
        MouvementStock.TypeMouvement type = champType.getValue();

        if (produit == null || type == null || champQuantite.getText().trim().isEmpty()) {
            messageErreur.setText("Veuillez remplir tous les champs obligatoires.");
            return;
        }

        int quantite;
        try {
            quantite = Integer.parseInt(champQuantite.getText().trim());
        } catch (NumberFormatException e) {
            messageErreur.setText("La quantite doit etre un nombre entier.");
            return;
        }

        if (quantite == 0) {
            messageErreur.setText("La quantite ne peut pas etre zero.");
            return;
        }

        if ((type == MouvementStock.TypeMouvement.ENTREE || type == MouvementStock.TypeMouvement.RETOUR)
                && quantite < 0) {
            messageErreur.setText("La quantite doit etre positive pour ce type de mouvement.");
            return;
        }

        Double prixAchatSaisi = null;

        // pour une reception, le prix d'achat et le prix de vente sont obligatoires
        if (type == MouvementStock.TypeMouvement.ENTREE) {
            if (champPrixAchat.getText().trim().isEmpty() || champPrixVente.getText().trim().isEmpty()) {
                messageErreur.setText("Veuillez indiquer le prix d'achat et le prix de vente.");
                return;
            }
            double prixAchat, prixVente;
            try {
                prixAchat = Double.parseDouble(champPrixAchat.getText().trim());
                prixVente = Double.parseDouble(champPrixVente.getText().trim());
            } catch (NumberFormatException e) {
                messageErreur.setText("Les prix doivent etre des nombres.");
                return;
            }
            if (prixAchat < 0 || prixVente < 0) {
                messageErreur.setText("Les prix ne peuvent pas etre negatifs.");
                return;
            }

            prixAchatSaisi = prixAchat;
            produitDAO.ajusterPrix(produit.getId(), prixAchat, prixVente);
            produit.setPrixAchat(prixAchat);
            produit.setPrix(prixVente);
        }

        int stockAvant = produit.getStockActuel();
        int stockApres = stockAvant + quantite;

        if (stockApres < 0) {
            messageErreur.setText("Le stock resultant ne peut pas etre negatif.");
            return;
        }

        produitDAO.ajusterStock(produit.getId(), stockApres);

        MouvementStock mouvement = new MouvementStock(
                produit, type, Math.abs(quantite), stockAvant, stockApres,
                champMotif.getText().trim(), utilisateurConnecte, prixAchatSaisi
        );
        mouvementStockDAO.enregistrer(mouvement);

        if (apresEnregistrement != null) apresEnregistrement.run();
        fermerFenetre();
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) champQuantite.getScene().getWindow();
        stage.close();
    }
}