package com.facturation.database;

import com.facturation.model.LigneFacture;
import com.facturation.model.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneFactureDAO {

    private Connection connection;
    private ProduitDAO produitDAO;

    public LigneFactureDAO() {
        this.connection = DatabaseConnection.getConnection();
        this.produitDAO = new ProduitDAO();
    }

    // ajouter une ligne liée à une facture
    public boolean ajouter(LigneFacture ligne, int factureId) {
        String sql = "INSERT INTO lignes_facture (facture_id, produit_id, quantite, prix_unitaire) "
                + "VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, factureId);
            stmt.setInt(2, ligne.getProduit().getId());
            stmt.setDouble(3, ligne.getQuantite());
            stmt.setDouble(4, ligne.getPrixUnitaire());

            int lignesAffectees = stmt.executeUpdate();
            if (lignesAffectees > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    ligne.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erreur ajout ligne facture : " + e.getMessage());
        }
        return false;
    }

    // récupérer toutes les lignes d'une facture
    public List<LigneFacture> getParFactureId(int factureId) {
        List<LigneFacture> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_facture WHERE facture_id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, factureId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                // on charge le produit complet depuis la BD
                Produit produit = produitDAO.getParId(rs.getInt("produit_id"));
                LigneFacture ligne = new LigneFacture(
                        rs.getInt("id"),
                        produit,
                        rs.getDouble("quantite"),
                        rs.getDouble("prix_unitaire")
                );
                lignes.add(ligne);
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération lignes : " + e.getMessage());
        }
        return lignes;
    }

    // supprimer une ligne
    public boolean supprimer(int id) {
        String sql = "DELETE FROM lignes_facture WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur suppression ligne : " + e.getMessage());
        }
        return false;
    }
}