package ma.eniad.app.dao;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.Resource;
import ma.eniad.model.Produit;
import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {
    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    private static final String COLONNES = "id, nom, description, prix, stock";

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(rs.getLong("id"), rs.getString("nom"),
                rs.getString("description"), rs.getBigDecimal("prix"), rs.getInt("stock"));
    }

    @Override
    public List<Produit> trouverTous() { return rechercher(null, "nom"); }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String ordre = switch (tri == null ? "nom" : tri) {
            case "prix" -> "prix ASC";
            case "prix_desc" -> "prix DESC";
            case "stock" -> "stock ASC";
            default -> "nom ASC";
        };
        String sql = "SELECT " + COLONNES + " FROM produit WHERE nom LIKE ? ORDER BY " + ordre;
        List<Produit> produits = new ArrayList<>();
        try (Connection c = dataSource.getConnection();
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

    @Override
    public Optional<Produit> trouverParId(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT " + COLONNES + " FROM produit WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de récupérer le produit.", e);
        }
    }

    @Override
    public Produit creer(Produit p) {
        String sql = "INSERT INTO produit(nom,description,prix,stock) VALUES(?,?,?,?)";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Identifiant généré introuvable.");
                p.setId(keys.getLong(1));
            }
            return p;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de créer le produit.", e);
        }
    }

    @Override
    public void modifier(Produit p) {
        String sql = "UPDATE produit SET nom=?,description=?,prix=?,stock=? WHERE id=?";
        try (Connection c = dataSource.getConnection();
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

    @Override
    public void supprimer(long id) {
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produit WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()))
                throw new ContrainteException("Ce produit a déjà été vendu : suppression impossible.", e);
            throw new DonneesException("Impossible de supprimer le produit.", e);
        }
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        if (quantite <= 0) throw new IllegalArgumentException("La quantité doit être positive.");
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection c = dataSource.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setLong(2, id);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de diminuer le stock.", e);
        }
    }
}
