package ma.eniad.web;

import jakarta.naming.InitialContext;
import jakarta.naming.NamingException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.eniad.app.dao.RegleMetierException;
import ma.eniad.app.service.PanierService;
import java.io.IOException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {
    private static final String SESSION_KEY = "panierService";

    private PanierService obtenirPanier(HttpSession session) throws NamingException {
        PanierService panier = (PanierService) session.getAttribute(SESSION_KEY);
        if (panier == null) {
            panier = (PanierService) new InitialContext().lookup("java:module/PanierService");
            session.setAttribute(SESSION_KEY, panier);
        }
        return panier;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            PanierService panier = obtenirPanier(req.getSession());
            req.setAttribute("lignes", panier.getLignes());
            req.setAttribute("total", panier.getTotal());
            req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
        } catch (NamingException e) {
            throw new ServletException("Impossible de créer le panier EJB.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        try {
            PanierService panier = obtenirPanier(session);
            String action = req.getParameter("action");
            if ("ajouter".equals(action)) {
                long id = Long.parseLong(req.getParameter("produitId"));
                int qte = Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(id, qte);
                session.setAttribute("message", "Produit ajouté au panier.");
            } else if ("retirer".equals(action)) {
                panier.retirer(Long.parseLong(req.getParameter("produitId")));
                session.setAttribute("message", "Ligne retirée du panier.");
            } else if ("commander".equals(action)) {
                panier.commander();
                session.removeAttribute(SESSION_KEY);
                session.setAttribute("message", "Commande validée. Le panier est vidé.");
            } else {
                session.setAttribute("message", "Action inconnue.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("message", "Identifiant ou quantité invalide.");
        } catch (RegleMetierException e) {
            session.setAttribute("message", e.getMessage());
        } catch (NamingException e) {
            throw new ServletException("Impossible de retrouver le panier.", e);
        }
        resp.sendRedirect(req.getContextPath() + "/panier");
    }
}
