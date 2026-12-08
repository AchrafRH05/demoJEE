package ma.eniad.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.eniad.app.dao.*;
import ma.eniad.model.Produit;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {
    private ProduitDao produitDao;

    @Override
    public void init() throws ServletException {
        produitDao = (ProduitDao) getServletContext().getAttribute("produitDao");
        if (produitDao == null) throw new ServletException("ProduitDao non initialisé.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null || "list".equals(action)) {
            String recherche = req.getParameter("q");
            String tri = req.getParameter("tri");
            req.setAttribute("produits", produitDao.rechercher(recherche, tri));
            req.setAttribute("q", recherche == null ? "" : recherche);
            req.setAttribute("tri", tri == null ? "nom" : tri);
            req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);
        } else if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
        } else if ("edit".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                Produit p = produitDao.trouverParId(id).orElse(null);
                if (p == null) { resp.sendError(404); return; }
                req.setAttribute("produit", p);
                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            } catch (NumberFormatException e) { resp.sendError(400); }
        } else resp.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("delete".equals(action)) {
            try {
                produitDao.supprimer(Long.parseLong(req.getParameter("id")));
                flash(req, "Produit supprimé.");
            } catch (NumberFormatException e) { resp.sendError(400); return; }
            catch (ContrainteException e) { flash(req, e.getMessage()); }
            resp.sendRedirect(req.getContextPath() + "/produits");
            return;
        }

        Map<String, String> erreurs = new HashMap<>();
        String idParam = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixParam = req.getParameter("prix");
        String stockParam = req.getParameter("stock");
        BigDecimal prix = null;
        int stock = 0;
        Long id = null;

        if (nom == null || nom.trim().length() < 2 || nom.trim().length() > 50)
            erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
        if (description != null && description.length() > 255)
            erreurs.put("description", "Description limitée à 255 caractères.");
        try {
            prix = new BigDecimal(prixParam.trim());
            if (prix.compareTo(BigDecimal.ZERO) <= 0) erreurs.put("prix", "Le prix doit être positif.");
        } catch (Exception e) { erreurs.put("prix", "Prix invalide."); }
        try {
            stock = Integer.parseInt(stockParam == null || stockParam.isBlank() ? "0" : stockParam);
            if (stock < 0) erreurs.put("stock", "Le stock ne peut pas être négatif.");
        } catch (NumberFormatException e) { erreurs.put("stock", "Stock invalide."); }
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

        if (id == null) produitDao.creer(p);
        else produitDao.modifier(p);
        flash(req, "Produit enregistré avec succès. ID : " + p.getId());
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    private void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("message", message);
    }
}
