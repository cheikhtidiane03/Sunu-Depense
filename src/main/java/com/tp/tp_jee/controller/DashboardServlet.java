package com.tp.tp_jee.controller;


import com.tp.tp_jee.service.DashboardService;
import com.tp.tp_jee.util.ServiceFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

/**
 * DashboardServlet : Affiche le tableau de bord.
 *
 * MVC - Contrôleur :
 * 1. Lit l'ID utilisateur depuis la session.
 * 2. Demande les statistiques au DashboardService.
 * 3. Passe les données à la JSP via les attributs de requête.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private DashboardService dashboardService;

    @Override
    public void init() {
        this.dashboardService = ServiceFactory.getDashboardService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        Long utilisateurId = (Long) session.getAttribute("utilisateurId");

        try {
            // Récupère toutes les stats du mois courant
            Map<String, Object> resume = dashboardService.resumeMoisCourant(utilisateurId);

            // Passe les données à la vue
            req.setAttribute("totalMois", resume.get("totalMois"));
            req.setAttribute("totalSemaine", resume.get("totalSemaine"));
            req.setAttribute("nombreDepenses", resume.get("nombreDepenses"));
            req.setAttribute("dernieresDepenses", resume.get("dernieresDepenses"));
            req.setAttribute("repartitionCategories", resume.get("repartitionCategories"));
            req.setAttribute("evolution", resume.get("evolution"));
            req.setAttribute("devise", session.getAttribute("utilisateurDevise"));

            req.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp").forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("erreur", "Erreur lors du chargement du tableau de bord.");
            req.getRequestDispatcher("/WEB-INF/views/dashboard/index.jsp").forward(req, resp);
        }
    }
}