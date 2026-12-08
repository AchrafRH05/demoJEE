package ma.eniad.app.dao;

import java.sql.*;

public class VenteDaoJdbc implements VenteDao {
    @Override
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) throw new IllegalArgumentException("La quantité doit être positive.");
        String select = "SELECT prix, stock FROM produit WHERE id=? FOR UPDATE";
        String update = "UPDATE produit SET stock=stock-? WHERE id=? AND stock>=?";
        String insert = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";

        try (Connection c = FabriqueConnexion.getConnection()) {
            c.setAutoCommit(false);
            try {
                java.math.BigDecimal prix;
                int stock;
                try (PreparedStatement ps = c.prepareStatement(select)) {
                    ps.setLong(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new DonneesException("Produit introuvable.");
                        prix = rs.getBigDecimal("prix");
                        stock = rs.getInt("stock");
                    }
                }
                if (stock < quantite)
                    throw new StockInsuffisantException("Stock insuffisant. Stock disponible : " + stock);

                try (PreparedStatement ps = c.prepareStatement(update)) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);
                    if (ps.executeUpdate() != 1) throw new StockInsuffisantException("Stock insuffisant.");
                }
                try (PreparedStatement ps = c.prepareStatement(insert)) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                try { c.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            } finally {
                try { c.setAutoCommit(true); } catch (SQLException ignored) { }
            }
        } catch (StockInsuffisantException | DonneesException e) {
            throw e;
        } catch (SQLException e) {
            throw new DonneesException("La vente a échoué ; aucune modification n'a été conservée.", e);
        }
    }
}
