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

    public boolean ajouter(Produit produit) {
        String sql = "INSERT INTO produits (nom, prix, unite, categorie, stock_actuel, stock_minimum, code_barre, prix_achat) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, produit.getNom());
            stmt.setDouble(2, produit.getPrix());
            stmt.setString(3, produit.getUnite().name());
            stmt.setString(4, produit.getCategorie().name());
            stmt.setInt(5, produit.getStockActuel());
            stmt.setInt(6, produit.getStockMinimum());
            if (produit.getCodeBarre() == null || produit.getCodeBarre().isBlank()) {
                stmt.setNull(7, Types.VARCHAR);
            } else {
                stmt.setString(7, produit.getCodeBarre());
            }
            stmt.setDouble(8, produit.getPrixAchat());

            int lignesAffectees = stmt.executeUpdate();
            if (lignesAffectees > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    produit.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erreur ajout produit : " + e.getMessage());
        }
        return false;
    }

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

    public Produit getParCodeBarre(String codeBarre) {
        String sql = "SELECT * FROM produits WHERE code_barre = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, codeBarre);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return construireProduit(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche par code-barres : " + e.getMessage());
        }
        return null;
    }

    public boolean existeCodeBarre(String codeBarre, int exclureId) {
        String sql = "SELECT COUNT(*) FROM produits WHERE code_barre = ? AND id != ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, codeBarre);
            stmt.setInt(2, exclureId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.out.println("Erreur verification code-barres : " + e.getMessage());
        }
        return false;
    }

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

    public List<Produit> getProduitsStockBas() {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE stock_actuel <= stock_minimum ORDER BY stock_actuel ASC";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                produits.add(construireProduit(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération stock bas : " + e.getMessage());
        }
        return produits;
    }

    public boolean modifier(Produit produit) {
        String sql = "UPDATE produits SET nom=?, prix=?, unite=?, categorie=?, "
                + "stock_actuel=?, stock_minimum=?, code_barre=?, prix_achat=? WHERE id=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, produit.getNom());
            stmt.setDouble(2, produit.getPrix());
            stmt.setString(3, produit.getUnite().name());
            stmt.setString(4, produit.getCategorie().name());
            stmt.setInt(5, produit.getStockActuel());
            stmt.setInt(6, produit.getStockMinimum());
            if (produit.getCodeBarre() == null || produit.getCodeBarre().isBlank()) {
                stmt.setNull(7, Types.VARCHAR);
            } else {
                stmt.setString(7, produit.getCodeBarre());
            }
            stmt.setDouble(8, produit.getPrixAchat());
            stmt.setInt(9, produit.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur modification produit : " + e.getMessage());
        }
        return false;
    }

    public boolean ajusterStock(int produitId, int nouveauStock) {
        String sql = "UPDATE produits SET stock_actuel = ? WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, nouveauStock);
            stmt.setInt(2, produitId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur ajustement stock : " + e.getMessage());
        }
        return false;
    }

    // utilise lors d'une reception : met a jour le prix d'achat et le prix de vente
    public boolean ajusterPrix(int produitId, double prixAchat, double prixVente) {
        String sql = "UPDATE produits SET prix_achat = ?, prix = ? WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setDouble(1, prixAchat);
            stmt.setDouble(2, prixVente);
            stmt.setInt(3, produitId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur ajustement prix : " + e.getMessage());
        }
        return false;
    }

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

    private Produit construireProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getDouble("prix"),
                Produit.Unite.valueOf(rs.getString("unite")),
                Produit.Categorie.valueOf(rs.getString("categorie")),
                rs.getInt("stock_actuel"),
                rs.getInt("stock_minimum"),
                rs.getString("code_barre"),
                rs.getDouble("prix_achat")
        );
    }
}