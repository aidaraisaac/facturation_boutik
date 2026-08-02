package com.facturation.controller;

import com.facturation.database.FactureDAO;
import com.facturation.model.Facture;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class RapportsController implements Initializable {

    @FXML private Label labelTotalJour;
    @FXML private Label labelTotalSemaine;
    @FXML private Label labelTotalMois;
    @FXML private TableView<Facture> tableFactures;
    @FXML private TableColumn<Facture, String> colId;
    @FXML private TableColumn<Facture, String> colDate;
    @FXML private TableColumn<Facture, String> colCaissier;
    @FXML private TableColumn<Facture, String> colTotal;
    @FXML private TableColumn<Facture, String> colStatut;

    private FactureDAO factureDAO = new FactureDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        actualiser();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getId())));

        // on affiche uniquement l'heure pour les factures du jour
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getDateFormatee()));

        colCaissier.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCaissier().getNom()));

        colTotal.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.format("%.0f FCFA", data.getValue().getTotal())
                ));

        colStatut.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatut().name()));
    }

    @FXML
    private void actualiser() {
        // mettre a jour les trois totaux
        double totalJour    = factureDAO.getTotalDuJour();
        double totalSemaine = factureDAO.getTotalDeLaSemaine();
        double totalMois    = factureDAO.getTotalDuMois();

        labelTotalJour.setText(String.format("%.0f FCFA", totalJour));
        labelTotalSemaine.setText(String.format("%.0f FCFA", totalSemaine));
        labelTotalMois.setText(String.format("%.0f FCFA", totalMois));

        // charger les factures du jour dans le tableau
        List<Facture> factures = factureDAO.getFacturesDuJour();
        tableFactures.setItems(FXCollections.observableArrayList(factures));
    }
}