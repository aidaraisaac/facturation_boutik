package com.facturation.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // les informations de connexion à PostgreSQL
    private static final String URL      = "jdbc:postgresql://localhost:5432/facturation";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "aidara"; // ← change ici

    // une seule connexion partagée dans toute l'application
    private static Connection connection = null;

    // méthode pour obtenir la connexion
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion PostgreSQL réussie !");
            }
        } catch (SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
        }
        return connection;
    }

    // méthode pour fermer la connexion proprement
    public static void fermerConnexion() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connexion fermée.");
            }
        } catch (SQLException e) {
            System.out.println("Erreur fermeture : " + e.getMessage());
        }
    }
}