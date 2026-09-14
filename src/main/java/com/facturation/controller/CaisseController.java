package com.facturation.controller;

import com.facturation.database.ProduitDAO;
import com.facturation.model.Facture;
import com.facturation.model.LigneFacture;
import com.facturation.model.Produit;
import com.facturation.model.Utilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class CaisseController implements Initializable {

    @FXML private TextField champScan;
    @FXML private Label messageScan;

    @FXML private TextField champRecherche;
    @FXML private TableView<Produit> tableProduits;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, String> colPrix;
    @FXML private TableColumn<Produit, String> colUnite;
    @FXML private TableColumn<Produit, String> colStock;
    @FXML private TableColumn<Produit, Void> colAjouter;

    @FXML private TableView<LigneFacture> tableFacture;
    @FXML private TableColumn<LigneFacture, String> colLigneNom;
    @FXML private TableColumn<LigneFacture, Void> colLigneQte;
    @FXML private TableColumn<LigneFacture, String> colLignePrix;
    @FXML private TableColumn<LigneFacture, Void> colLigneSuppr;
    @FXML private Label labelTotal;
    @FXML private Label labelCaissier;
    @FXML private Button btnEncaisser;

    private ProduitDAO produitDAO = new ProduitDAO();
    private Facture factureEnCours;
    private Utilisateur caissierConnecte;
    private ObservableList<LigneFacture> lignesFacture = FXCollections.observableArrayList();
    private ObservableList<Produit> listeProduits = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonneProduits();
        configurerColonnesFacture();
        chargerProduits();
    }

    public void initialiser(Utilisateur utilisateur) {
        this.caissierConnecte = utilisateur;
        labelCaissier.setText("Caissier : " + utilisateur.getNom());
        nouvelleFacture();
    }

    @FXML
    public void nouvelleFacture() {
        factureEnCours = new Facture(caissierConnecte);
        lignesFacture.clear();
        tableFacture.setItems(lignesFacture);
        mettreAJourTotal();
    }

    @FXML
    private void scannerProduit() {
        String code = champScan.getText().trim();
        champScan.clear();
        if (code.isEmpty()) return;

        Produit produit = produitDAO.getParCodeBarre(code);

        if (produit == null) {
            messageScan.setText("Aucun produit trouve pour ce code.");
            return;
        }
        if (produit.getStockActuel() <= 0) {
            messageScan.setText(produit.getNom() + " - stock epuise.");
            return;
        }

        messageScan.setText(produit.getNom() + " - " + String.format("%.0f FCFA", produit.getPrix())
                + " - stock : " + produit.getStockActuel());
        ajouterProduitALaFacture(produit);
    }

    private void configurerColonneProduits() {

        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        colPrix.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.0f FCFA", data.getValue().getPrix())));
        colUnite.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnite().name()));
        colStock.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getStockActuel())));

        colAjouter.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Ajouter");
            {
                btn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");
                btn.setOnAction(e -> {
                    Produit produit = getTableRow().getItem();
                    if (produit != null) ajouterProduitALaFacture(produit);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void configurerColonnesFacture() {

        colLigneNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProduit().getNom()));
        colLignePrix.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.0f FCFA", data.getValue().getSousTotal())));

        colLigneQte.setCellFactory(col -> new TableCell<>() {
            private final Button btnMoins = new Button("-");
            private final Label  qteLabel = new Label();
            private final Button btnPlus  = new Button("+");
            private final HBox   boite    = new HBox(5, btnMoins, qteLabel, btnPlus);
            {
                boite.setStyle("-fx-alignment: CENTER;");
                btnMoins.setStyle("-fx-cursor: hand; -fx-font-weight: bold;");
                btnPlus.setStyle("-fx-cursor: hand; -fx-font-weight: bold;");

                btnPlus.setOnAction(e -> {
                    LigneFacture ligne = getTableRow().getItem();
                    if (ligne != null) {
                        ligne.setQuantite(ligne.getQuantite() + 1);
                        tableFacture.refresh();
                        mettreAJourTotal();
                    }
                });
                btnMoins.setOnAction(e -> {
                    LigneFacture ligne = getTableRow().getItem();
                    if (ligne != null) {
                        if (ligne.getQuantite() > 1) {
                            ligne.setQuantite(ligne.getQuantite() - 1);
                            tableFacture.refresh();
                            mettreAJourTotal();
                        } else {
                            supprimerLigne(ligne);
                        }
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    qteLabel.setText(String.valueOf((int) getTableRow().getItem().getQuantite()));
                    setGraphic(boite);
                }
            }
        });

        colLigneSuppr.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("X");
            {
                btn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                btn.setOnAction(e -> {
                    LigneFacture ligne = getTableRow().getItem();
                    if (ligne != null) supprimerLigne(ligne);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void chargerProduits() {
        List<Produit> produits = produitDAO.getTous();
        listeProduits.setAll(produits);
        tableProduits.setItems(listeProduits);
    }

    @FXML
    private void rechercherProduit() {
        String motCle = champRecherche.getText().trim();
        if (motCle.isEmpty()) {
            chargerProduits();
        } else {
            listeProduits.setAll(produitDAO.rechercherParNom(motCle));
        }
    }

    private void ajouterProduitALaFacture(Produit produit) {
        for (LigneFacture ligne : lignesFacture) {
            if (ligne.getProduit().getId() == produit.getId()) {
                ligne.setQuantite(ligne.getQuantite() + 1);
                tableFacture.refresh();
                mettreAJourTotal();
                return;
            }
        }
        LigneFacture nouvelleLigne = new LigneFacture(produit, 1);
        factureEnCours.ajouterLigne(nouvelleLigne);
        lignesFacture.add(nouvelleLigne);
        mettreAJourTotal();
    }

    private void supprimerLigne(LigneFacture ligne) {
        factureEnCours.supprimerLigne(ligne);
        lignesFacture.remove(ligne);
        mettreAJourTotal();
    }

    private void mettreAJourTotal() {
        labelTotal.setText(String.format("%.0f FCFA", factureEnCours.getTotal()));
    }

    @FXML
    private void ouvrirEncaissement() {
        if (lignesFacture.isEmpty()) {
            Alert alerte = new Alert(Alert.AlertType.WARNING);
            alerte.setTitle("Facture vide");
            alerte.setHeaderText("Aucun produit dans la facture.");
            alerte.setContentText("Ajoutez au moins un produit avant d'encaisser.");
            alerte.showAndWait();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/caisse/encaissement.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Encaissement");
            stage.setResizable(false);

            EncaissementController controller = loader.getController();
            controller.initialiser(factureEnCours, () -> {
                nouvelleFacture();
                chargerProduits();
            });

            stage.showAndWait();
        } catch (IOException e) {
            System.out.println("Erreur ouverture encaissement : " + e.getMessage());
        }
    }

    @FXML
    private void seDeconnecter() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/facturation/login.fxml"));
            Stage stage = (Stage) champRecherche.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 400, 450));
            stage.setTitle("Facturation - Connexion");
        } catch (IOException e) {
            System.out.println("Erreur deconnexion : " + e.getMessage());
        }
    }
}