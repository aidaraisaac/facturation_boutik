package com.facturation.controller;

import com.facturation.database.FactureDAO;
import com.facturation.database.ProduitDAO;
import com.facturation.service.ImprimanteService;
import com.facturation.model.Facture;
import com.facturation.model.LigneFacture;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class EncaissementController implements Initializable {

    @FXML private TableView<LigneFacture> tableRecap;
    @FXML private TableColumn<LigneFacture, String> colNom;
    @FXML private TableColumn<LigneFacture, String> colQte;
    @FXML private TableColumn<LigneFacture, String> colTotal;
    @FXML private Label labelTotal;
    @FXML private TextField champMontantRecu;
    @FXML private Label labelMonnaie;
    @FXML private Label messageErreur;

    private Facture facture;
    private Runnable apresValidation;
    private FactureDAO factureDAO = new FactureDAO();
    private ProduitDAO produitDAO = new ProduitDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
    }

    // appele depuis CaisseController
    public void initialiser(Facture facture, Runnable apresValidation) {
        this.facture = facture;
        this.apresValidation = apresValidation;

        // remplir le tableau recap
        tableRecap.setItems(FXCollections.observableArrayList(facture.getLignes()));

        // afficher le total
        labelTotal.setText(String.format("%.0f FCFA", facture.getTotal()));
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getProduit().getNom()));

        colQte.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.valueOf((int) data.getValue().getQuantite())
                ));

        colTotal.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.format("%.0f FCFA", data.getValue().getSousTotal())
                ));
    }

    // calcule la monnaie en temps reel pendant la frappe
    @FXML
    private void calculerMonnaie() {
        String texte = champMontantRecu.getText().trim();

        if (texte.isEmpty()) {
            labelMonnaie.setText("---");
            return;
        }

        try {
            double montantRecu = Double.parseDouble(texte);
            double monnaie = montantRecu - facture.getTotal();

            if (monnaie < 0) {
                labelMonnaie.setText("Insuffisant");
                labelMonnaie.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-text-fill: #e74c3c;");
            } else {
                labelMonnaie.setText(String.format("%.0f FCFA", monnaie));
                labelMonnaie.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-text-fill: #27ae60;");
            }

        } catch (NumberFormatException e) {
            labelMonnaie.setText("---");
        }
    }

    @FXML
    private void validerPaiement() {
        String texte = champMontantRecu.getText().trim();

        // verifier que le champ n'est pas vide
        if (texte.isEmpty()) {
            messageErreur.setText("Veuillez saisir le montant recu.");
            return;
        }

        // verifier que c'est un nombre
        double montantRecu;
        try {
            montantRecu = Double.parseDouble(texte);
        } catch (NumberFormatException e) {
            messageErreur.setText("Le montant doit etre un nombre.");
            return;
        }

        // verifier que le montant est suffisant
        if (montantRecu < facture.getTotal()) {
            messageErreur.setText("Montant insuffisant.");
            return;
        }

        // valider le paiement dans l'objet facture
        facture.validerPaiement(montantRecu);

        // enregistrer la facture dans la base de donnees
        boolean succes = factureDAO.enregistrer(facture);

        if (!succes) {
            messageErreur.setText("Erreur lors de l'enregistrement.");
            return;
        }

// mettre a jour le stock de chaque produit vendu
        for (LigneFacture ligne : facture.getLignes()) {
            ligne.getProduit().reduireStock((int) ligne.getQuantite());
            produitDAO.modifier(ligne.getProduit());
        }

// proposer d'imprimer le recu
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Paiement valide");
        confirmation.setHeaderText("Paiement enregistre avec succes.");
        confirmation.setContentText("Voulez-vous imprimer le recu ?");

        confirmation.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.OK) {
                ImprimanteService imprimante = new ImprimanteService(
                        facture, "ALIMENTATION BON SAMARITAIN"
                );
                imprimante.imprimer();
            }
        });

// executer l'action apres validation
        if (apresValidation != null) {
            apresValidation.run();
        }

        fermerFenetre();
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) champMontantRecu.getScene().getWindow();
        stage.close();
    }
}