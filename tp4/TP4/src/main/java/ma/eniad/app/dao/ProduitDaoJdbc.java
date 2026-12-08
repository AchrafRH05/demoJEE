package ma.eniad.app.dao;

import ma.eniad.model.Produit;
import java.sql.*;
import java.util.*;

public class ProduitDaoJdbc implements ProduitDao {
    private static final String COLONNES = "id, nom, description, prix, stock";

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(rs.getLong("id"), rs.getString("nom"),
                rs.getString("description"), rs.getBigDecimal("prix"), rs.getInt("stock"));
    }

    public List<Produit> trouverTous() { return rechercher(null, "nom"); }

    public List<Produit> rechercher(String motCle, String tri) {
        String colonne = switch (tri == null ? "nom" : tri) {
            case "prix" -> "prix ASC";
            case "prix_desc" -> "prix DESC";
            case "stock" -> "stock ASC";
            default -> "nom ASC";
        };
        String sql = "SELECT " + COLONNES + " FROM produit WHERE nom LIKE ? ORDER BY " + colonne;
        List<Produit> produits = new ArrayList<>();
        try (Connection c = FabriqueConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + (motCle == null ? "" : motCle.trim()) + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) produits.add(versProduit(rs));
            }
            return produits;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de rechercher les produits.", e);
        }
    }

    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT " + COLONNES + " FROM produit WHERE id = ?";
        try (Connection c = FabriqueConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de récupérer le produit.", e);
        }
    }

    public Produit creer(Produit p) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection c = FabriqueConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getLong(1));
                else throw new SQLException("Aucun identifiant généré.");
            }
            return p;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de créer le produit.", e);
        }
    }

    public void modifier(Produit p) {
        String sql = "UPDATE produit SET nom=?, description=?, prix=?, stock=? WHERE id=?";
        try (Connection c = FabriqueConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            remplir(ps, p);
            ps.setLong(5, p.getId());
            if (ps.executeUpdate() == 0) throw new DonneesException("Produit introuvable.");
        } catch (SQLException e) {
            throw new DonneesException("Impossible de modifier le produit.", e);
        }
    }

    private void remplir(PreparedStatement ps, Produit p) throws SQLException {
        ps.setString(1, p.getNom());
        ps.setString(2, p.getDescription());
        ps.setBigDecimal(3, p.getPrix());
        ps.setInt(4, p.getStock());
    }

    public void supprimer(long id) {
        try (Connection c = FabriqueConnexion.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produit WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()))
                throw new ContrainteException("Ce produit a déjà été vendu : suppression impossible.", e);
            throw new DonneesException("Impossible de supprimer le produit.", e);
        }
    }
}
