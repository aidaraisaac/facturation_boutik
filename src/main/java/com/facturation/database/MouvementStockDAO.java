package com.facturation.database;

import com.facturation.model.MouvementStock;
import com.facturation.model.Produit;
import com.facturation.model.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MouvementStockDAO {

    private Connection connection;
    private ProduitDAO produitDAO;
    private UtilisateurDAO utilisateurDAO;

    public MouvementStockDAO() {
        this.connection = DatabaseConnection.getConnection();
        this.produitDAO = new ProduitDAO();
        this.utilisateurDAO = new UtilisateurDAO();
    }

    public boolean enregistrer(MouvementStock mouvement) {
        String sql = "INSERT INTO mouvements_stock "
                + "(produit_id, type_mouvement, quantite, stock_avant, stock_apres, "
                + "motif, utilisateur_id, date_mouvement, facture_id, prix_achat) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, mouvement.getProduit().getId());
            stmt.setString(2, mouvement.getType().name());
            stmt.setInt(3, mouvement.getQuantite());
            stmt.setInt(4, mouvement.getStockAvant());
            stmt.setInt(5, mouvement.getStockApres());
            stmt.setString(6, mouvement.getMotif());
            stmt.setInt(7, mouvement.getUtilisateur().getId());
            stmt.setTimestamp(8, Timestamp.valueOf(mouvement.getDateMouvement()));
            if (mouvement.getFactureId() == null) {
                stmt.setNull(9, Types.INTEGER);
            } else {
                stmt.setInt(9, mouvement.getFactureId());
            }
            if (mouvement.getPrixAchat() == null) {
                stmt.setNull(10, Types.DECIMAL);
            } else {
                stmt.setDouble(10, mouvement.getPrixAchat());
            }

            int lignesAffectees = stmt.executeUpdate();
            if (lignesAffectees > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    mouvement.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erreur enregistrement mouvement stock : " + e.getMessage());
        }
        return false;
    }

    public List<MouvementStock> getTous() {
        String sql = "SELECT * FROM mouvements_stock ORDER BY date_mouvement DESC";
        return executerRequeteListe(sql);
    }

    public List<MouvementStock> getParProduit(int produitId) {
        String sql = "SELECT * FROM mouvements_stock WHERE produit_id = ? ORDER BY date_mouvement DESC";
        List<MouvementStock> mouvements = new ArrayList<>();
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, produitId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                mouvements.add(construireMouvement(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur historique produit : " + e.getMessage());
        }
        return mouvements;
    }

    private List<MouvementStock> executerRequeteListe(String sql) {
        List<MouvementStock> mouvements = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                mouvements.add(construireMouvement(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération mouvements : " + e.getMessage());
        }
        return mouvements;
    }

    private MouvementStock construireMouvement(ResultSet rs) throws SQLException {
        Produit produit = produitDAO.getParId(rs.getInt("produit_id"));
        Utilisateur utilisateur = utilisateurDAO.getParId(rs.getInt("utilisateur_id"));

        int factureIdBrut = rs.getInt("facture_id");
        Integer factureId = rs.wasNull() ? null : factureIdBrut;

        double prixAchatBrut = rs.getDouble("prix_achat");
        Double prixAchat = rs.wasNull() ? null : prixAchatBrut;

        return new MouvementStock(
                rs.getInt("id"),
                produit,
                MouvementStock.TypeMouvement.valueOf(rs.getString("type_mouvement")),
                rs.getInt("quantite"),
                rs.getInt("stock_avant"),
                rs.getInt("stock_apres"),
                rs.getString("motif"),
                utilisateur,
                rs.getTimestamp("date_mouvement").toLocalDateTime(),
                factureId,
                prixAchat
        );
    }
}