package com.facturation;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/facturation/login.fxml"));
        Scene scene = new Scene(loader.load(), 400, 450);

        stage.setTitle("Facturation - Connexion");
        stage.setScene(scene);
        stage.setResizable(false); // taille fixe pour le login
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
