package ma.eniad.app.dao;

import ma.eniad.model.Produit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Comparator;

public class ProduitDaoMemoire implements ProduitDao {
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new java.math.BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new java.math.BigDecimal("650.00"), 20));
        creer(new Produit(null, "Clavier", "Clavier mécanique", new java.math.BigDecimal("249.00"), 12));
        creer(new Produit(null, "Écran", "Écran 24 pouces", new java.math.BigDecimal("1490.00"), 0));
    }

    public List<Produit> trouverTous() { return rechercher(null, "nom"); }

    public List<Produit> rechercher(String motCle, String tri) {
        String q = motCle == null ? "" : motCle.trim().toLowerCase(Locale.ROOT);
        List<Produit> result = new ArrayList<>();
        for (Produit p : produits.values()) {
            if (p.getNom().toLowerCase(Locale.ROOT).contains(q)) result.add(p);
        }
        Comparator<Produit> cmp = switch (normaliserTri(tri)) {
            case "prix" -> Comparator.comparing(Produit::getPrix);
            case "prix_desc" -> Comparator.comparing(Produit::getPrix).reversed();
            case "stock" -> Comparator.comparingInt(Produit::getStock);
            default -> Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);
        };
        result.sort(cmp.thenComparing(Produit::getId));
        return result;
    }

    private String normaliserTri(String tri) {
        return Set.of("nom", "prix", "prix_desc", "stock").contains(tri) ? tri : "nom";
    }

    public Optional<Produit> trouverParId(long id) { return Optional.ofNullable(produits.get(id)); }

    public Produit creer(Produit p) {
        p.setId(sequence.incrementAndGet());
        produits.put(p.getId(), p);
        return p;
    }

    public void modifier(Produit p) {
        if (p.getId() == null || !produits.containsKey(p.getId())) throw new DonneesException("Produit introuvable");
        produits.put(p.getId(), p);
    }

    public void supprimer(long id) { produits.remove(id); }
}
