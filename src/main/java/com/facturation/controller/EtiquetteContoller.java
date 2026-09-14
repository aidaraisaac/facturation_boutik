package com.facturation.controller;
import com.facturation.model.Produit;
import com.facturation.util.BarcodeGenerator;
import javafx.fxml.FXML;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public class EtiquetteContoller {

    @FXML private VBox carteEtiquettte;
    @FXML private Label labelNomProduit;
    @FXML private Label labelCode;
    @FXML private ImageView imageCodeBarre;


    public void initialiser (Produit produit) {
        labelNomProduit.setText(produit.getNom());
        labelCode.setText(produit.getCodeBarre());
        try {
            imageCodeBarre.setImage(BarcodeGenerator.genererImage(produit.getCodeBarre(), 300, 100));
        } catch (Exception e){
            System.out.println("Erreur génération image code-barres : " + e.getMessage());

        }
    }

    @FXML
    private void imprimer () {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            Alert alerte = new Alert (Alert.AlertType.ERROR);
            alerte.setTitle("Impression");
            alerte.setHeaderText("Aucune imprimante trouvée");
            alerte.showAndWait();
            return;
        }

        boolean accepte = job.showPrintDialog(carteEtiquettte.getScene().getWindow());
        if (accepte) {
            boolean ok = job.printPage(carteEtiquettte);
            if (ok) job.endJob();
        }
    }
}
