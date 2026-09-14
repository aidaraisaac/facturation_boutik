package com.facturation.database;

import com.facturation.model.Facture;
import com.facturation.model.LigneFacture;
import com.facturation.model.MouvementStock;
import com.facturation.model.Produit;
import com.facturation.model.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {

    private Connection connection;
    private LigneFactureDAO ligneFactureDAO;
    private UtilisateurDAO utilisateurDAO;
    private ProduitDAO produitDAO;
    private MouvementStockDAO mouvementStockDAO;

    public FactureDAO() {
        this.connection = DatabaseConnection.getConnection();
        this.ligneFactureDAO = new LigneFactureDAO();
        this.utilisateurDAO = new UtilisateurDAO();
        this.produitDAO = new ProduitDAO();
        this.mouvementStockDAO = new MouvementStockDAO();
    }

    // enregistrement complet d'une vente : facture + lignes + diminution du stock
    // + historique des mouvements, dans une seule transaction
    public boolean validerVente(Facture facture) {
        try {
            connection.setAutoCommit(false);

            // verifier que le stock est suffisant pour chaque ligne
            for (LigneFacture ligne : facture.getLignes()) {
                Produit produitActuel = produitDAO.getParId(ligne.getProduit().getId());
                if (produitActuel.getStockActuel() < ligne.getQuantite()) {
                    connection.rollback();
                    connection.setAutoCommit(true);
                    System.out.println("Stock insuffisant pour : " + produitActuel.getNom());
                    return false;
                }
            }

            String sqlFacture = "INSERT INTO factures (date_heure, caissier_id, montant_recu, statut) "
                    + "VALUES (?, ?, ?, ?)";
            PreparedStatement stmtFacture = connection.prepareStatement(sqlFacture, Statement.RETURN_GENERATED_KEYS);
            stmtFacture.setTimestamp(1, Timestamp.valueOf(facture.getDateHeure()));
            stmtFacture.setInt(2, facture.getCaissier().getId());
            stmtFacture.setDouble(3, facture.getMontantRecu());
            stmtFacture.setString(4, facture.getStatut().name());
            stmtFacture.executeUpdate();

            ResultSet rsFacture = stmtFacture.getGeneratedKeys();
            if (rsFacture.next()) {
                facture.setId(rsFacture.getInt(1));
            }

            for (LigneFacture ligne : facture.getLignes()) {
                ligneFactureDAO.ajouter(ligne, facture.getId());

                Produit produit = ligne.getProduit();
                int stockAvant = produit.getStockActuel();
                int quantiteVendue = (int) ligne.getQuantite();
                int stockApres = stockAvant - quantiteVendue;

                produitDAO.ajusterStock(produit.getId(), stockApres);
                produit.setStockActuel(stockApres);

                MouvementStock mouvement = new MouvementStock(
                        produit,
                        MouvementStock.TypeMouvement.SORTIE,
                        quantiteVendue,
                        stockAvant,
                        stockApres,
                        "Vente - facture #" + facture.getId(),
                        facture.getCaissier()
                );
                mouvement.setFactureId(facture.getId());
                mouvementStockDAO.enregistrer(mouvement);
            }

            connection.commit();
            connection.setAutoCommit(true);
            return true;

        } catch (SQLException e) {
            try {
                connection.rollback();
                connection.setAutoCommit(true);
            } catch (SQLException rollbackEx) {
                System.out.println("Erreur rollback : " + rollbackEx.getMessage());
            }
            System.out.println("Erreur validation vente : " + e.getMessage());
            return false;
        }
    }

    public Facture getParId(int id) {
        String sql = "SELECT f.*, u.nom, u.login, u.mot_de_passe, u.role "
                + "FROM factures f "
                + "JOIN utilisateurs u ON f.caissier_id = u.id "
                + "WHERE f.id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Facture facture = construireFacture(rs);
                facture.getLignes().addAll(ligneFactureDAO.getParFactureId(id));
                return facture;
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération facture : " + e.getMessage());
        }
        return null;
    }

    public double getTotalDuJour() {
        String sql = "SELECT COALESCE(SUM(lf.quantite * lf.prix_unitaire), 0) "
                + "FROM lignes_facture lf "
                + "JOIN factures f ON lf.facture_id = f.id "
                + "WHERE DATE(f.date_heure) = CURRENT_DATE AND f.statut = 'PAYEE'";
        return executerRequeteTotal(sql);
    }

    public double getTotalDeLaSemaine() {
        String sql = "SELECT COALESCE(SUM(lf.quantite * lf.prix_unitaire), 0) "
                + "FROM lignes_facture lf "
                + "JOIN factures f ON lf.facture_id = f.id "
                + "WHERE f.date_heure >= DATE_TRUNC('week', NOW()) AND f.statut = 'PAYEE'";
        return executerRequeteTotal(sql);
    }

    public double getTotalDuMois() {
        String sql = "SELECT COALESCE(SUM(lf.quantite * lf.prix_unitaire), 0) "
                + "FROM lignes_facture lf "
                + "JOIN factures f ON lf.facture_id = f.id "
                + "WHERE f.date_heure >= DATE_TRUNC('month', NOW()) AND f.statut = 'PAYEE'";
        return executerRequeteTotal(sql);
    }

    public List<Facture> getFacturesDuJour() {
        String sql = "SELECT f.*, u.nom, u.login, u.mot_de_passe, u.role "
                + "FROM factures f "
                + "JOIN utilisateurs u ON f.caissier_id = u.id "
                + "WHERE DATE(f.date_heure) = CURRENT_DATE "
                + "ORDER BY f.date_heure DESC";

        List<Facture> factures = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Facture facture = construireFacture(rs);
                facture.getLignes().addAll(ligneFactureDAO.getParFactureId(facture.getId()));
                factures.add(facture);
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération factures du jour : " + e.getMessage());
        }
        return factures;
    }

    private double executerRequeteTotal(String sql) {
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.out.println("Erreur calcul total : " + e.getMessage());
        }
        return 0;
    }

    private Facture construireFacture(ResultSet rs) throws SQLException {
        Utilisateur caissier = new Utilisateur(
                rs.getInt("caissier_id"),
                rs.getString("nom"),
                rs.getString("login"),
                rs.getString("mot_de_passe"),
                Utilisateur.Role.valueOf(rs.getString("role"))
        );
        return new Facture(
                rs.getInt("id"),
                rs.getTimestamp("date_heure").toLocalDateTime(),
                caissier,
                Facture.Statut.valueOf(rs.getString("statut")),
                rs.getDouble("montant_recu")
        );
    }
}