package ma.eniad.app.dao;

public interface VenteDao {
    void enregistrer(long produitId, int quantite);
    long compterPourProduit(long produitId);
}
