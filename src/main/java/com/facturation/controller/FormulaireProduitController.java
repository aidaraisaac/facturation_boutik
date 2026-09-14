package com.facturation.controller;

import com.facturation.database.ProduitDAO;
import com.facturation.model.Produit;
import com.facturation.util.BarcodeGenerator;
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
    @FXML private TextField champPrixAchat;
    @FXML private ComboBox<Produit.Unite> champUnite;
    @FXML private ComboBox<Produit.Categorie> champCategorie;
    @FXML private TextField champStockActuel;
    @FXML private TextField champStockMinimum;
    @FXML private TextField champCodeBarre;
    @FXML private Label messageErreur;

    private ProduitDAO produitDAO = new ProduitDAO();
    private Produit produitAModifier = null;
    private Runnable apresEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        champUnite.setItems(FXCollections.observableArrayList(Produit.Unite.values()));
        champCategorie.setItems(FXCollections.observableArrayList(Produit.Categorie.values()));
    }

    public void modeAjout(Runnable apresEnregistrement) {
        this.apresEnregistrement = apresEnregistrement;
        labelTitre.setText("Ajouter un produit");
        champPrixAchat.setText("0");
    }

    public void modeModification(Produit produit, Runnable apresEnregistrement) {
        this.produitAModifier = produit;
        this.apresEnregistrement = apresEnregistrement;
        labelTitre.setText("Modifier un produit");

        champNom.setText(produit.getNom());
        champPrix.setText(String.valueOf(produit.getPrix()));
        champPrixAchat.setText(String.valueOf(produit.getPrixAchat()));
        champUnite.setValue(produit.getUnite());
        champCategorie.setValue(produit.getCategorie());
        champStockActuel.setText(String.valueOf(produit.getStockActuel()));
        champStockMinimum.setText(String.valueOf(produit.getStockMinimum()));
        champCodeBarre.setText(produit.getCodeBarre() != null ? produit.getCodeBarre() : "");
    }

    @FXML
    private void genererCodeBarre() {
        int idActuel = produitAModifier != null ? produitAModifier.getId() : -1;
        String code = BarcodeGenerator.genererCodeInterne();
        while (produitDAO.existeCodeBarre(code, idActuel)) {
            code = BarcodeGenerator.genererCodeInterne();
        }
        champCodeBarre.setText(code);
    }

    @FXML
    private void enregistrer() {
        if (champNom.getText().trim().isEmpty() ||
                champPrix.getText().trim().isEmpty() ||
                champUnite.getValue() == null ||
                champCategorie.getValue() == null) {
            messageErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        double prix, prixAchat;
        try {
            prix = Double.parseDouble(champPrix.getText().trim());
            prixAchat = champPrixAchat.getText().trim().isEmpty()
                    ? 0 : Double.parseDouble(champPrixAchat.getText().trim());
        } catch (NumberFormatException e) {
            messageErreur.setText("Les prix doivent etre des nombres.");
            return;
        }

        int stockActuel, stockMinimum;
        try {
            stockActuel  = Integer.parseInt(champStockActuel.getText().trim());
            stockMinimum = Integer.parseInt(champStockMinimum.getText().trim());
        } catch (NumberFormatException e) {
            messageErreur.setText("Les stocks doivent etre des nombres entiers.");
            return;
        }

        String codeBarre = champCodeBarre.getText().trim();
        if (!codeBarre.isEmpty()) {
            int idActuel = produitAModifier != null ? produitAModifier.getId() : -1;
            if (produitDAO.existeCodeBarre(codeBarre, idActuel)) {
                messageErreur.setText("Ce code-barres est deja utilise par un autre produit.");
                return;
            }
        }

        if (produitAModifier == null) {
            Produit nouveau = new Produit(
                    champNom.getText().trim(),
                    prix,
                    champUnite.getValue(),
                    champCategorie.getValue(),
                    stockActuel,
                    stockMinimum,
                    codeBarre.isEmpty() ? null : codeBarre,
                    prixAchat
            );
            produitDAO.ajouter(nouveau);
        } else {
            produitAModifier.setNom(champNom.getText().trim());
            produitAModifier.setPrix(prix);
            produitAModifier.setPrixAchat(prixAchat);
            produitAModifier.setUnite(champUnite.getValue());
            produitAModifier.setCategorie(champCategorie.getValue());
            produitAModifier.setStockActuel(stockActuel);
            produitAModifier.setStockMinimum(stockMinimum);
            produitAModifier.setCodeBarre(codeBarre.isEmpty() ? null : codeBarre);
            produitDAO.modifier(produitAModifier);
        }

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