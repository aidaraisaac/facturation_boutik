package com.facturation.controller;

import com.facturation.model.Utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import javafx.scene.Node;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminController {

    @FXML private Label labelUtilisateur;
    @FXML private StackPane contenuPrincipal;

    private Utilisateur utilisateurConnecte;

    // appelé depuis LoginController après connexion réussie
    public void initialiser(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;
        labelUtilisateur.setText("Connecté : " + utilisateur.getNom());
    }

    @FXML
    private void afficherProduits(){
        try{
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/admin/produits.fxml")
            );
            contenuPrincipal.getChildren().clear();
            contenuPrincipal.getChildren().add(loader.load());
        } catch (IOException e) {
            System.out.println("Erreur chargement produits : " + e.getMessage());
        }
    }


    @FXML
    private void afficherRapports() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/admin/rapports.fxml")
            );
            contenuPrincipal.getChildren().clear();
            contenuPrincipal.getChildren().add(loader.load());
        } catch (IOException e) {
            System.out.println("Erreur chargement rapports : " + e.getMessage());
        }
    }

    @FXML
    private void afficherUtilisateurs() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/admin/utilisateurs.fxml")
            );
            contenuPrincipal.getChildren().clear();
            contenuPrincipal.getChildren().add(loader.load());
        } catch (IOException e) {
            System.out.println("Erreur chargement utilisateurs : " + e.getMessage());
        }
    }

    @FXML
    private void seDeconnecter() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/facturation/login.fxml")
            );
            Stage stage = (Stage) contenuPrincipal.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 400, 450));
            stage.setTitle("Facturation - Connexion");
        } catch (IOException e) {
            System.out.println("Erreur deconnexion : " + e.getMessage());
        }
    }
}