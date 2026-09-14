package com.facturation.controller;

import com.facturation.database.MouvementStockDAO;
import com.facturation.database.ProduitDAO;
import com.facturation.model.MouvementStock;
import com.facturation.model.Produit;
import com.facturation.model.Utilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class MouvementsStockController implements Initializable {

    @FXML private TableView<Produit> tableStockBas;
    @FXML private TableColumn<Produit, String> colAlerteNom;
    @FXML private TableColumn<Produit, String> colAlerteStock;
    @FXML private TableColumn<Produit, String> colAlerteMinimum;

    @FXML private TableView<MouvementStock> tableMouvements;
    @FXML private TableColumn<MouvementStock, String> colDate;
    @FXML private TableColumn<MouvementStock, String> colProduit;
    @FXML private TableColumn<MouvementStock, String> colType;
    @FXML private TableColumn<MouvementStock, String> colQuantite;
    @FXML private TableColumn<MouvementStock, String> colStockApres;
    @FXML private TableColumn<MouvementStock, String> colPrixAchatMouvement;
    @FXML private TableColumn<MouvementStock, String> colMotif;
    @FXML private TableColumn<MouvementStock, String> colUtilisateur;

    private ProduitDAO produitDAO = new ProduitDAO();
    private MouvementStockDAO mouvementStockDAO = new MouvementStockDAO();
    private Utilisateur utilisateurConnecte;

    public void setUtilisateurConnecte(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        actualiser();
    }

    private void configurerColonnes() {
        colAlerteNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        colAlerteStock.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStockActuel())));
        colAlerteMinimum.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStockMinimum())));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        colDate.setCellValueFactory(data -> {
            LocalDateTime date = data.getValue().getDateMouvement();
            return new SimpleStringProperty(date != null ? date.format(formatter) : "-");
        });
        colProduit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProduit().getNom()));
        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType().name()));
        colQuantite.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getQuantite())));
        colStockApres.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getStockApres())));
        colPrixAchatMouvement.setCellValueFactory(data -> {
            Double prixAchat = data.getValue().getPrixAchat();
            return new SimpleStringProperty(prixAchat != null ? String.format("%.0f FCFA", prixAchat) : "-");
        });
        colMotif.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getMotif() != null ? data.getValue().getMotif() : ""));
        colUtilisateur.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUtilisateur().getNom()));
    }

    @FXML
    private void actualiser() {
        List<Produit> stockBas = produitDAO.getProduitsStockBas();
        tableStockBas.setItems(FXCollections.observableArrayList(stockBas));

        List<MouvementStock> mouvements = mouvementStockDAO.getTous();
        tableMouvements.setItems(FXCollections.observableArrayList(mouvements));
    }

    @FXML
    private void ouvrirFormulaireMouvement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/facturation/admin/formulaire_mouvement.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Nouveau mouvement de stock");
            stage.setResizable(false);

            FormulaireMouvementController controller = loader.getController();
            controller.initialiser(utilisateurConnecte, this::actualiser);

            stage.showAndWait();
        } catch (IOException e) {
            System.out.println("Erreur ouverture formulaire mouvement : " + e.getMessage());
        }
    }
}