package ma.eniad.web;

import jakarta.ejb.EJB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.eniad.app.dao.ContrainteException;
import ma.eniad.app.dao.DonneesException;
import ma.eniad.app.dao.RegleMetierException;
import ma.eniad.app.service.CatalogueService;
import ma.eniad.model.Produit;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {
    @EJB private CatalogueService catalogueService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        try {
            if (action == null || "list".equals(action)) {
                String q = req.getParameter("q");
                String tri = req.getParameter("tri");
                req.setAttribute("produits", catalogueService.lister(q, tri));
                req.setAttribute("q", q == null ? "" : q);
                req.setAttribute("tri", tri == null ? "nom" : tri);
                req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);
            } else if ("new".equals(action)) {
                req.setAttribute("produit", new Produit());
                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            } else if ("edit".equals(action)) {
                long id = Long.parseLong(req.getParameter("id"));
                Produit p = catalogueService.trouver(id).orElse(null);
                if (p == null) { resp.sendError(404); return; }
                req.setAttribute("produit", p);
                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            } else resp.sendError(404);
        } catch (NumberFormatException e) { resp.sendError(400); }
        catch (DonneesException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/erreur-bd.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            try {
                catalogueService.supprimer(Long.parseLong(req.getParameter("id")));
                flash(req, "Produit supprimé.");
            } catch (NumberFormatException e) { resp.sendError(400); return; }
            catch (RegleMetierException | ContrainteException e) { flash(req, e.getMessage()); }
            catch (DonneesException e) { flash(req, e.getMessage()); }
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        Map<String, String> erreurs = new HashMap<>();
        Long id = null;
        String idParam = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        BigDecimal prix = null;
        int stock = 0;

        if (nom == null || nom.trim().length() < 2 || nom.trim().length() > 50)
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        if (description != null && description.length() > 255)
            erreurs.put("description", "Description limitée à 255 caractères.");
        try {
            prix = new BigDecimal(req.getParameter("prix").trim());
            if (prix.compareTo(BigDecimal.ZERO) <= 0) erreurs.put("prix", "Le prix doit être positif.");
        } catch (Exception e) { erreurs.put("prix", "Prix invalide."); }
        try {
            stock = Integer.parseInt(req.getParameter("stock"));
            if (stock < 0) erreurs.put("stock", "Le stock ne peut pas être négatif.");
        } catch (Exception e) { erreurs.put("stock", "Stock invalide."); }
        try { if (idParam != null && !idParam.isBlank()) id = Long.parseLong(idParam); }
        catch (NumberFormatException e) { erreurs.put("id", "Identifiant invalide."); }

        Produit p = new Produit(id, nom == null ? "" : nom.trim(),
                description == null ? "" : description.trim(), prix, stock);
        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", p);
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            return;
        }
        try {
            catalogueService.enregistrer(p);
            flash(req, "Produit enregistré avec succès. ID : " + p.getId());
            resp.sendRedirect(req.getContextPath() + "/produits");
        } catch (RuntimeException e) {
            req.setAttribute("erreurs", Map.of("global", e.getMessage()));
            req.setAttribute("produit", p);
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
        }
    }

    private void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("message", message);
    }
}
