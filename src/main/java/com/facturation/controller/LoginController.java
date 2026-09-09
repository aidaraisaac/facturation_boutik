package com.facturation.controller;

import com.facturation.database.UtilisateurDAO;
import com.facturation.model.Utilisateur;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;


public class LoginController {

    @FXML private TextField loginField;
    @FXML private PasswordField motDePasseField;
    @FXML private Label messageErreur;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();


    // methode appelée lorsqu'on clique sur se connecter
    @FXML
    private void seConnecter(){
        String login = loginField.getText().trim();
        String motDePasse = motDePasseField.getText().trim();

        //verifions que les champs ne sont pas vides
        if (login.isEmpty() || motDePasse.isEmpty()){
            messageErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        //verifier dans la base de données
        Utilisateur utilisateur = utilisateurDAO.connecter(login, motDePasse);
        if (utilisateur == null){
            messageErreur.setText("Login ou mot de passe incorrect.");
            return;
        }

        //rediriger selon le role
        if (utilisateur.isAdmin()){
            ouvrirEspace("/com/facturation/admin/admin.fxml", "Espace Admin", utilisateur);
        } else {
            ouvrirEspace("/com/facturation/caisse/caisse.fxml", "Espace Caisse", utilisateur);
        }
    }
    // ouvrir un nouvel écran et fermer la fenetre de login
    private void ouvrirEspace(String fxmlPath, String titre, Utilisateur utilisateur) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load(), 1024, 700);

            Object controller = loader.getController();
            if (controller instanceof AdminController) {
                ((AdminController) controller).initialiser(utilisateur);
            } else if (controller instanceof CaisseController) {
                ((CaisseController) controller).initialiser(utilisateur);
            }

            Stage stage = (Stage) loginField.getScene().getWindow();
            stage.setTitle(titre);
            stage.setScene(scene);
            // fixer la taille minimale pour que la fenetre ne bouge pas
            stage.setMinWidth(1024);
            stage.setMinHeight(700);
            stage.show();

        } catch (IOException e) {
            messageErreur.setText("Erreur lors du chargement : " + e.getMessage());
        }
    }
}
