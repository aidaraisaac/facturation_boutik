package com.facturation.database;

import com.facturation.model.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    private Connection connection;

    public ProduitDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    // Ajouter un produit dans la BD
    public boolean ajouter(Produit produit) {
        String sql = "INSERT INTO produits (nom, prix, unite, categorie, stock_actuel, stock_minimum) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, produit.getNom());
            stmt.setDouble(2, produit.getPrix());
            stmt.setString(3, produit.getUnite().name());
            stmt.setString(4, produit.getCategorie().name());
            stmt.setInt(5, produit.getStockActuel());
            stmt.setInt(6, produit.getStockMinimum());

            int lignesAffectees = stmt.executeUpdate();

            // récupérer l'id généré par PostgreSQL
            if (lignesAffectees > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    produit.setId(rs.getInt(1)); // on met l'id dans l'objet
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erreur ajout produit : " + e.getMessage());
        }
        return false;
    }

    //  Récupérer tous les produits
    public List<Produit> getTous() {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits ORDER BY nom";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                produits.add(construireProduit(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération produits : " + e.getMessage());
        }
        return produits;
    }

    // Chercher un produit par son id
    public Produit getParId(int id) {
        String sql = "SELECT * FROM produits WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return construireProduit(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche produit : " + e.getMessage());
        }
        return null;
    }

    // Chercher des produits par nom (pour la barre de recherche)
    public List<Produit> rechercherParNom(String motCle) {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE LOWER(nom) LIKE LOWER(?) ORDER BY nom";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, "%" + motCle + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                produits.add(construireProduit(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche : " + e.getMessage());
        }
        return produits;
    }

    // Modifier un produit existant
    public boolean modifier(Produit produit) {
        String sql = "UPDATE produits SET nom=?, prix=?, unite=?, categorie=?, "
                + "stock_actuel=?, stock_minimum=? WHERE id=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, produit.getNom());
            stmt.setDouble(2, produit.getPrix());
            stmt.setString(3, produit.getUnite().name());
            stmt.setString(4, produit.getCategorie().name());
            stmt.setInt(5, produit.getStockActuel());
            stmt.setInt(6, produit.getStockMinimum());
            stmt.setInt(7, produit.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur modification produit : " + e.getMessage());
        }
        return false;
    }

    // Supprimer un produit
    public boolean supprimer(int id) {
        String sql = "DELETE FROM produits WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur suppression produit : " + e.getMessage());
        }
        return false;
    }

    // Méthode privée : construire un Produit à partir d'une ligne SQL
    private Produit construireProduit(ResultSet rs) throws SQLException {

        String uniteStr = rs.getString("unite");
        String categorieStr = rs.getString("categorie");

        Produit.Unite unite = null;
        Produit.Categorie categorie = null;

        try {
            if (uniteStr != null) {
                unite = Produit.Unite.valueOf(uniteStr.toUpperCase());
            }
            if (categorieStr != null) {
                categorie = Produit.Categorie.valueOf(categorieStr.toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Enum invalide : unite=" + uniteStr + ", categorie=" + categorieStr);
        }

        return new Produit(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("prix"),
                unite,
                categorie,
                rs.getInt("stock_actuel"),
                rs.getInt("stock_minimum")
        );
    }
}