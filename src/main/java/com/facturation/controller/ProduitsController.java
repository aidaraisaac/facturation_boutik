package com.facturation.controller;

import com.facturation.database.ProduitDAO;
import com.facturation.model.Produit;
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

public class ProduitsController implements Initializable {

    @FXML private TableView<Produit> tableProduits;
    @FXML private TableColumn<Produit, String> colNom;
    @FXML private TableColumn<Produit, String> colCategorie;
    @FXML private TableColumn<Produit, String> colPrix;
    @FXML private TableColumn<Produit, String> colUnite;
    @FXML private TableColumn<Produit, String> colStock;
    @FXML private TableColumn<Produit, Void> colActions;
    @FXML private TextField champRecherche;
    @FXML private TableColumn<Produit, String> colPrixAchat;
    @FXML private TableColumn<Produit, String> colMarge;

    private ProduitDAO produitDAO = new ProduitDAO();
    private ObservableList<Produit> listeProduits = FXCollections.observableArrayList();

    // cette méthode est appelée automatiquement au chargement du FXML
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        chargerProduits();
    }

    // configurer ce que chaque colonne affiche
    private void configurerColonnes() {

        // pour chaque colonne on dit quelle valeur afficher
        colNom.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNom()));

        colCategorie.setCellValueFactory(data -> {
            Produit p = data.getValue();
            return new SimpleStringProperty(
                    p.getCategorie() != null ? p.getCategorie().name() : ""
            );
        });

        colPrix.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getPrix() + " FCFA"));

        colPrixAchat.setCellValueFactory(data -> {
            Produit p = data.getValue();
            return new SimpleStringProperty(
                    p.hasPrixAchat() ? String.format("%.0f FCFA", p.getPrixAchat()) : "-"
            );
        });

        colMarge.setCellValueFactory(data -> {
            Produit p = data.getValue();
            return new SimpleStringProperty(
                    p.hasPrixAchat() ? String.format("%.0f FCFA", p.getMarge()) : "-"
            );
        });

        colUnite.setCellValueFactory(data -> {
            Produit p = data.getValue();
            return new SimpleStringProperty(
                    p.getUnite() != null ? p.getUnite().name() : ""
            );
        });

        colStock.setCellValueFactory(data -> {
            Produit p = data.getValue();
            int stockActuel = p.getStockActuel();
            String stock = String.valueOf(stockActuel);

            if (p.isStockBas()) {
                stock += " (bas)";
            }
            return new SimpleStringProperty(stock);
        });

        // colonne actions : deux boutons Modifier et Supprimer
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier   = new Button("Modifier");
            private final Button btnSupprimer  = new Button("Supprimer");
            private final HBox boite           = new HBox(5, btnModifier, btnSupprimer);

            {
                // style des boutons
                btnModifier.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-cursor: hand;");
                btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");

                // action modifier
                btnModifier.setOnAction(e -> {
                    // on recupere le produit directement depuis la ligne du tableau
                    Produit produit = getTableRow().getItem();
                    if (produit != null) {
                        ouvrirFormulaireModification(produit);
                    }
                });

                // action supprimer
                btnSupprimer.setOnAction(e -> {
                    Produit produit = getTableView().getItems().get(getIndex());
                    confirmerSuppression(produit);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : boite);
            }
        });
    }

    // charger tous les produits depuis la base de données
    private void chargerProduits() {
        List<Produit> produits = produitDAO.getTous();
        listeProduits.setAll(produits);
        tableProduits.setItems(listeProduits);
    }

    // recherche en temps réel pendant la frappe
    @FXML
    private void rechercherProduit() {
        String motCle = champRecherche.getText().trim();
        if (motCle.isEmpty()) {
            chargerProduits();
        } else {
            List<Produit> resultats = produitDAO.rechercherParNom(motCle);
            listeProduits.setAll(resultats);
        }
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    private void ouvrirFormulaireModification(Produit produit) {
        ouvrirFormulaire(produit);
    }

    // méthode commune qui gere les deux modes
    private void ouvrirFormulaire(Produit produit) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/admin/formulaire_produit.fxml")
            );

            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(produit == null ? "Ajouter un produit" : "Modifier un produit");
            stage.setResizable(false);

            FormulaireProduitController controller = loader.getController();


            if (produit == null) {
                controller.modeAjout(this::chargerProduits);
            } else {
                controller.modeModification(produit, this::chargerProduits);
            }

            stage.showAndWait(); // attend que la fenetre soit fermee

        } catch (IOException e) {
            System.out.println("Erreur ouverture formulaire : " + e.getMessage());
        }
    }

    private void confirmerSuppression(Produit produit) {
        // demander confirmation avant de supprimer
        Alert alerte = new Alert(Alert.AlertType.CONFIRMATION);
        alerte.setTitle("Confirmation");
        alerte.setHeaderText("Supprimer " + produit.getNom() + " ?");
        alerte.setContentText("Cette action est irreversible.");

        alerte.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.OK) {
                produitDAO.supprimer(produit.getId());
                chargerProduits(); // rafraichir le tableau
            }
        });
    }
}