package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.eniad.app.dao.*;

@Stateless
public class VenteService {
    @Inject private ProduitDao produitDao;
    @Inject private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (quantite <= 0)
            throw new RegleMetierException("La quantité doit être positive.");
        if (produitDao.trouverParId(produitId).isEmpty())
            throw new RegleMetierException("Produit introuvable.");
        if (!produitDao.diminuerStock(produitId, quantite))
            throw new StockInsuffisantException("Stock insuffisant : vente refusée.");
        venteDao.enregistrer(produitId, quantite);
    }
}
