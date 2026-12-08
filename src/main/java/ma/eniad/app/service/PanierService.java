package ma.eniad.app.service;

import jakarta.ejb.*;
import jakarta.inject.Inject;
import ma.eniad.app.dao.RegleMetierException;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.model.LignePanier;
import ma.eniad.model.Produit;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;

@Stateful
@StatefulTimeout(value = 20, unit = java.util.concurrent.TimeUnit.MINUTES)
@TransactionManagement(TransactionManagementType.CONTAINER)
public class PanierService implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject private ProduitDao produitDao;
    @EJB private VenteService venteService;

    private final Map<Long, LignePanier> lignes = new LinkedHashMap<>();

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) throw new RegleMetierException("La quantité doit être positive.");
        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Produit introuvable."));
        LignePanier ligne = lignes.get(produitId);
        int nouvelleQuantite = quantite + (ligne == null ? 0 : ligne.getQuantite());
        if (nouvelleQuantite > produit.getStock())
            throw new StockInsuffisantException("La quantité demandée dépasse le stock disponible.");
        lignes.put(produitId, new LignePanier(produit, nouvelleQuantite));
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes.values());
    }

    public BigDecimal getTotal() {
        return lignes.values().stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    @Remove(retainIfException = true)
    public void commander() {
        if (lignes.isEmpty()) throw new RegleMetierException("Le panier est vide.");
        // Toutes les ventes participent à la même transaction JTA.
        for (LignePanier ligne : lignes.values()) {
            venteService.vendre(ligne.getProduit().getId(), ligne.getQuantite());
        }
        lignes.clear();
    }
}
