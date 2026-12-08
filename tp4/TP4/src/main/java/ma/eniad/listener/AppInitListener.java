package ma.eniad.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.ProduitDaoJdbc;
import ma.eniad.app.dao.VenteDao;
import ma.eniad.app.dao.VenteDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        ProduitDao produitDao = new ProduitDaoJdbc();
        VenteDao venteDao = new VenteDaoJdbc();
        context.setAttribute("produitDao", produitDao);
        context.setAttribute("venteDao", venteDao);
        System.out.println("TP4 JDBC : DAOs initialisés.");
    }
}
