package com.facturation.controller;


import com.facturation.database.ProduitDAO;
import com.facturation.model.Produit;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class FormulaireProduitController implements Initializable {
    @FXML private Label labelTitre;
    @FXML private TextField champNom;
    @FXML private TextField champPrix;
    @FXML private ComboBox<Produit.Unite> champUnite;
    @FXML private ComboBox<Produit.Categorie> champCategorie;
    @FXML private TextField champStockActuel;
    @FXML private TextField champStockMinimum;
    @FXML private Label messageErreur;

    private ProduitDAO produitDAO = new ProduitDAO();
    private Produit produitAModifier = null; //null = mode ajout
    private Runnable apresEnregistrement; //action a executer

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //remplir les combobox avec les valeurs des enum
        champUnite.setItems(FXCollections.observableArrayList(Produit.Unite.values()));
        champCategorie.setItems(FXCollections.observableArrayList(Produit.Categorie.values()));
    }

    // appele depuis ProduitsController en mode ajout
    public void modeAjout(Runnable apresEnregistrement) {
        this.apresEnregistrement = apresEnregistrement;
        labelTitre.setText("Ajouter un produit");
    }

    // appele depuis ProduitsController en mode modification
    public void modeModification(Produit produit, Runnable apresEnregistrement) {
        this.produitAModifier = produit;
        this.apresEnregistrement = apresEnregistrement;
        labelTitre.setText("Modifier un produit");

        // pre-remplir les champs avec les valeurs actuelles
        champNom.setText(produit.getNom());
        champPrix.setText(String.valueOf(produit.getPrix()));
        champUnite.setValue(produit.getUnite());
        champCategorie.setValue(produit.getCategorie());
        champStockActuel.setText(String.valueOf(produit.getStockActuel()));
        champStockMinimum.setText(String.valueOf(produit.getStockMinimum()));
    }
    @FXML
    private void enregistrer() {
        // verifier que les champs obligatoires sont remplis
        if (champNom.getText().trim().isEmpty() ||
                champPrix.getText().trim().isEmpty() ||
                champUnite.getValue() == null ||
                champCategorie.getValue() == null) {

            messageErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        // verifier que le prix est bien un nombre
        double prix;
        try {
            prix = Double.parseDouble(champPrix.getText().trim());
        } catch (NumberFormatException e) {
            messageErreur.setText("Le prix doit etre un nombre.");
            return;
        }

        // verifier que les stocks sont bien des entiers
        int stockActuel, stockMinimum;
        try {
            stockActuel  = Integer.parseInt(champStockActuel.getText().trim());
            stockMinimum = Integer.parseInt(champStockMinimum.getText().trim());
        } catch (NumberFormatException e) {
            messageErreur.setText("Les stocks doivent etre des nombres entiers.");
            return;
        }

        if (produitAModifier == null) {
            // mode ajout : creer un nouveau produit
            Produit nouveau = new Produit(
                    champNom.getText().trim(),
                    prix,
                    champUnite.getValue(),
                    champCategorie.getValue(),
                    stockActuel,
                    stockMinimum
            );
            produitDAO.ajouter(nouveau);

        } else {
            // mode modification : mettre a jour le produit existant
            produitAModifier.setNom(champNom.getText().trim());
            produitAModifier.setPrix(prix);
            produitAModifier.setUnite(champUnite.getValue());
            produitAModifier.setCategorie(champCategorie.getValue());
            produitAModifier.setStockActuel(stockActuel);
            produitAModifier.setStockMinimum(stockMinimum);
            produitDAO.modifier(produitAModifier);
        }

        // executer l'action apres enregistrement (rafraichir le tableau)
        if (apresEnregistrement != null) {
            apresEnregistrement.run();
        }

        fermerFenetre();
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) champNom.getScene().getWindow();
        stage.close();
    }
    }
