package com.facturation.controller;

import com.facturation.database.UtilisateurDAO;
import com.facturation.model.Utilisateur;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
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

public class UtilisateursController implements Initializable {

    @FXML private TableView<Utilisateur> tableUtilisateurs;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colLogin;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, Void> colActions;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        configurerColonnes();
        chargerUtilisateurs();
    }

    private void configurerColonnes() {
        colNom.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getNom()));

        colLogin.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getLogin()));

        colRole.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getRole().name()));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnModifier  = new Button("Modifier");
            private final Button btnSupprimer = new Button("Supprimer");
            private final HBox boite          = new HBox(5, btnModifier, btnSupprimer);

            {
                btnModifier.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-cursor: hand;");
                btnSupprimer.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");

                btnModifier.setOnAction(e -> {
                    Utilisateur u = getTableRow().getItem();
                    if (u != null) ouvrirFormulaire(u);
                });

                btnSupprimer.setOnAction(e -> {
                    Utilisateur u = getTableRow().getItem();
                    if (u != null) confirmerSuppression(u);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : boite);
            }
        });
    }

    private void chargerUtilisateurs() {
        List<Utilisateur> utilisateurs = utilisateurDAO.getTous();
        tableUtilisateurs.setItems(FXCollections.observableArrayList(utilisateurs));
    }

    @FXML
    private void ouvrirFormulaireAjout() {
        ouvrirFormulaire(null);
    }

    private void ouvrirFormulaire(Utilisateur utilisateur) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/admin/formulaire_utilisateur.fxml")
            );
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(utilisateur == null ? "Ajouter un utilisateur" : "Modifier un utilisateur");
            stage.setResizable(false);

            FormulaireUtilisateurController controller = loader.getController();
            if (utilisateur == null) {
                controller.modeAjout(this::chargerUtilisateurs);
            } else {
                controller.modeModification(utilisateur, this::chargerUtilisateurs);
            }

            stage.showAndWait();

        } catch (IOException e) {
            System.out.println("Erreur ouverture formulaire utilisateur : " + e.getMessage());
        }
    }

    private void confirmerSuppression(Utilisateur utilisateur) {
        Alert alerte = new Alert(Alert.AlertType.CONFIRMATION);
        alerte.setTitle("Confirmation");
        alerte.setHeaderText("Supprimer " + utilisateur.getNom() + " ?");
        alerte.setContentText("Cette action est irreversible.");

        alerte.showAndWait().ifPresent(reponse -> {
            if (reponse == ButtonType.OK) {
                utilisateurDAO.supprimer(utilisateur.getId());
                chargerUtilisateurs();
            }
        });
    }
}