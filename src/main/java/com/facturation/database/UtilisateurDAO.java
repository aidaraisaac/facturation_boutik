package com.facturation.database;

import com.facturation.model.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    private Connection connection;

    public UtilisateurDAO() {
        this.connection = DatabaseConnection.getConnection();
    }

    // vérifier le login et mot de passe (pour l'écran de connexion)
    public Utilisateur connecter(String login, String motDePasse) {
        String sql = "SELECT * FROM utilisateurs WHERE login = ? AND mot_de_passe = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, login);
            stmt.setString(2, motDePasse);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return construireUtilisateur(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erreur connexion utilisateur : " + e.getMessage());
        }
        return null; // null = login incorrect
    }

    // ajouter un utilisateur
    public boolean ajouter(Utilisateur utilisateur) {
        String sql = "INSERT INTO utilisateurs (nom, login, mot_de_passe, role) VALUES (?, ?, ?, ?)";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, utilisateur.getNom());
            stmt.setString(2, utilisateur.getLogin());
            stmt.setString(3, utilisateur.getMotDePasse());
            stmt.setString(4, utilisateur.getRole().name());

            int lignesAffectees = stmt.executeUpdate();
            if (lignesAffectees > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    utilisateur.setId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Erreur ajout utilisateur : " + e.getMessage());
        }
        return false;
    }

    // récupérer tous les utilisateurs
    public List<Utilisateur> getTous() {
        List<Utilisateur> utilisateurs = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY nom";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                utilisateurs.add(construireUtilisateur(rs));
            }
        } catch (SQLException e) {
            System.out.println("Erreur récupération utilisateurs : " + e.getMessage());
        }
        return utilisateurs;
    }

    // modifier un utilisateur
    public boolean modifier(Utilisateur utilisateur) {
        String sql = "UPDATE utilisateurs SET nom=?, login=?, mot_de_passe=?, role=? WHERE id=?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, utilisateur.getNom());
            stmt.setString(2, utilisateur.getLogin());
            stmt.setString(3, utilisateur.getMotDePasse());
            stmt.setString(4, utilisateur.getRole().name());
            stmt.setInt(5, utilisateur.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur modification utilisateur : " + e.getMessage());
        }
        return false;
    }

    // supprimer un utilisateur
    public boolean supprimer(int id) {
        String sql = "DELETE FROM utilisateurs WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Erreur suppression utilisateur : " + e.getMessage());
        }
        return false;
    }

    public Utilisateur getParId(int id) {
        String sql = "SELECT * FROM utilisateurs WHERE id = ?";
        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return construireUtilisateur(rs);
            }
        } catch (SQLException e) {
            System.out.println("Erreur recherche utilisateur : " + e.getMessage());
        }
        return null;
    }

    // méthode privée : construire un Utilisateur depuis une ligne SQL
    private Utilisateur construireUtilisateur(ResultSet rs) throws SQLException {
        return new Utilisateur(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("login"),
                rs.getString("mot_de_passe"),
                Utilisateur.Role.valueOf(rs.getString("role"))
        );
    }
}