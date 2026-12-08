package ma.eniad.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.eniad.app.dao.StockInsuffisantException;
import ma.eniad.app.dao.VenteDao;
import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {
    private VenteDao venteDao;

    @Override
    public void init() throws ServletException {
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
        if (venteDao == null) throw new ServletException("VenteDao non initialisé.");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        try {
            long produitId = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));
            if (quantite <= 0) throw new IllegalArgumentException();
            venteDao.vendre(produitId, quantite);
            req.getSession().setAttribute("message", "Vente enregistrée avec succès.");
        } catch (StockInsuffisantException e) {
            req.getSession().setAttribute("message", e.getMessage());
        } catch (IllegalArgumentException e) {
            req.getSession().setAttribute("message", "Identifiant ou quantité invalide.");
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
