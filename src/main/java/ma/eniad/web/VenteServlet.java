package ma.eniad.web;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import ma.eniad.app.service.VenteService;
import ma.eniad.app.dao.RegleMetierException;
import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {
    @EJB private VenteService venteService;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            long id = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));
            venteService.vendre(id, quantite);
            req.getSession().setAttribute("message", "Vente enregistrée avec succès.");
        } catch (NumberFormatException e) {
            req.getSession().setAttribute("message", "Identifiant ou quantité invalide.");
        } catch (RegleMetierException e) {
            req.getSession().setAttribute("message", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
