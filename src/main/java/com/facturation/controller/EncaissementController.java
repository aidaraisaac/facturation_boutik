package com.facturation.controller;

import com.facturation.database.FactureDAO;
import com.facturation.model.Facture;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class EncaissementController {

    @FXML private Label labelTotal;
    @FXML private Label labelMonnaie;
    @FXML private TextField champMontantRecu;
    @FXML private Label messageErreur;

    private Facture facture;
    private Runnable apresPaiement;
    private FactureDAO factureDAO = new FactureDAO();

    public void initialiser(Facture facture, Runnable apresPaiement) {
        this.facture = facture;
        this.apresPaiement = apresPaiement;
        labelTotal.setText(String.format("%.0f FCFA", facture.getTotal()));
    }

    @FXML
    private void calculerMonnaie() {
        try {
            double montantRecu = Double.parseDouble(champMontantRecu.getText().trim());
            labelMonnaie.setText(String.format("%.0f FCFA", montantRecu - facture.getTotal()));
            messageErreur.setText("");
        } catch (NumberFormatException e) {
            labelMonnaie.setText("0 FCFA");
        }
    }

    @FXML
    private void validerPaiement() {
        double montantRecu;
        try {
            montantRecu = Double.parseDouble(champMontantRecu.getText().trim());
        } catch (NumberFormatException e) {
            messageErreur.setText("Veuillez saisir un montant valide.");
            return;
        }

        if (montantRecu < facture.getTotal()) {
            messageErreur.setText("Montant insuffisant.");
            return;
        }

        facture.validerPaiement(montantRecu);
        boolean ok = factureDAO.validerVente(facture);

        if (!ok) {
            messageErreur.setText("Erreur lors de l'enregistrement. Verifiez le stock disponible.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.INFORMATION);
        confirmation.setTitle("Vente enregistree");
        confirmation.setHeaderText("Paiement valide.");
        confirmation.setContentText("Monnaie a rendre : " + String.format("%.0f FCFA", facture.getMonnaie()));
        confirmation.showAndWait();

        if (apresPaiement != null) apresPaiement.run();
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