package com.facturation.database;

import com.facturation.model.Facture;
import com.facturation.model.Utilisateur;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {

    private Connection connection;
    private LigneFactureDAO ligneFactureDAO;
    private UtilisateurDAO utilisateurDAO;

    public FactureDAO() {
        this.connection = DatabaseConnection.getConnection();
        this.ligneFactureDAO = new LigneFactureDAO();
        this.utilisateurDAO = new UtilisateurDAO();
    }

    // enregistrer une facture complète (facture + toutes ses lignes)
    public boolean enregistrer(Facture facture) {
        String sql = "INSERT INTO factures (date_heure, caissier_id, montant_recu, statut) "
                + "VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setTimestamp(1, Timestamp.valueOf(facture.getDateHeure()));
            stmt.setInt(2, facture.getCaissier().getId());
            stmt.setDouble(3, facture.getMontantRecu());
            stmt.setString(4, facture.getStatut().name());

            int lignesAffectees = stmt.executeUpdate();
            if (lignesAffectees > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    facture.setId(rs.getInt(1));
                }
                // enregistrer chaque ligne de la facture
                for (var ligne : facture.getLignes()) {
                    ligneFactureDAO.ajouter(ligne, facture.getId());
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erreur enregistrement facture : " + e.getMessage());
        }
        return false;
    }

    // récupérer une facture par son id avec toutes ses lignes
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
                // charger les lignes de cette facture
                facture.getLignes().addAll(ligneFactureDAO.getParFactureId(id));
                return facture;
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération facture : " + e.getMessage());
        }
        return null;
    }

    // total des ventes du jour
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

    // récupérer toutes les factures du jour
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
                // charger les lignes pour que getTotal() fonctionne
                facture.getLignes().addAll(
                        ligneFactureDAO.getParFactureId(facture.getId())
                );
                factures.add(facture);
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération factures du jour : " + e.getMessage());
        }
        return factures;
    }

    // méthode privée : exécuter une requête qui retourne un total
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

    // méthode privée : exécuter une requête qui retourne une liste de factures
    private List<Facture> executerRequeteListe(String sql) {
        List<Facture> factures = new ArrayList<>();
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                factures.add(construireFacture(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération factures : " + e.getMessage());
        }
        return factures;
    }

    // méthode privée : construire une Facture depuis une ligne SQL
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
                Facture.Statut.valueOf(rs.getString("statut")),  // statut en 4e
                rs.getDouble("montant_recu")                     // montantRecu en 5e
        );

    }
}
