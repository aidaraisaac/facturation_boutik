package com.facturation.controller;

import com.facturation.database.UtilisateurDAO;
import com.facturation.model.Utilisateur;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.net.URL;
import java.util.ResourceBundle;

public class FormulaireUtilisateurController implements Initializable {

    @FXML private Label labelTitre;
    @FXML private TextField champNom;
    @FXML private TextField champLogin;
    @FXML private PasswordField champMotDePasse;
    @FXML private ComboBox<Utilisateur.Role> champRole;
    @FXML private Label messageErreur;

    private UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private Utilisateur utilisateurAModifier = null;
    private Runnable apresEnregistrement;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        champRole.setItems(FXCollections.observableArrayList(Utilisateur.Role.values()));
    }

    public void modeAjout(Runnable apresEnregistrement) {
        this.apresEnregistrement = apresEnregistrement;
        labelTitre.setText("Ajouter un utilisateur");
    }

    public void modeModification(Utilisateur utilisateur, Runnable apresEnregistrement) {
        this.utilisateurAModifier = utilisateur;
        this.apresEnregistrement = apresEnregistrement;
        labelTitre.setText("Modifier un utilisateur");

        champNom.setText(utilisateur.getNom());
        champLogin.setText(utilisateur.getLogin());
        champRole.setValue(utilisateur.getRole());
        // on ne pre-remplit pas le mot de passe pour la securite
    }

    @FXML
    private void enregistrer() {
        if (champNom.getText().trim().isEmpty() ||
                champLogin.getText().trim().isEmpty() ||
                champRole.getValue() == null) {
            messageErreur.setText("Veuillez remplir tous les champs.");
            return;
        }

        if (utilisateurAModifier == null) {
            // mode ajout : le mot de passe est obligatoire
            if (champMotDePasse.getText().trim().isEmpty()) {
                messageErreur.setText("Veuillez entrer un mot de passe.");
                return;
            }
            Utilisateur nouveau = new Utilisateur(
                    champNom.getText().trim(),
                    champLogin.getText().trim(),
                    champMotDePasse.getText().trim(),
                    champRole.getValue()
            );
            utilisateurDAO.ajouter(nouveau);

        } else {
            // mode modification
            utilisateurAModifier.setNom(champNom.getText().trim());
            utilisateurAModifier.setLogin(champLogin.getText().trim());
            utilisateurAModifier.setRole(champRole.getValue());

            // on change le mot de passe seulement si l'admin en a saisi un nouveau
            if (!champMotDePasse.getText().trim().isEmpty()) {
                utilisateurAModifier.setMotDePasse(champMotDePasse.getText().trim());
            }
            utilisateurDAO.modifier(utilisateurAModifier);
        }

        if (apresEnregistrement != null) {
            apresEnregistrement.run();
        }
        fermerFenetre();
    }

    @FXML
    private void annuler() {
        fermerFenetre();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) champNom.getScene().getWindow();
        stage.close();
    }
}