package com.tp.tp_jee.controller;

import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.service.UtilisateurService;
import com.tp.tp_jee.util.ServiceFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(urlPatterns = {"/profil", "/profil/modifier"})
public class ProfilServlet extends HttpServlet {

    private UtilisateurService utilisateurService;

    @Override
    public void init() {
        this.utilisateurService = ServiceFactory.getUtilisateurService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);

        utilisateurService.trouverParId(utilisateurId).ifPresent(u -> {
            req.setAttribute("utilisateur", u);
        });

        req.getRequestDispatcher("/WEB-INF/views/auth/profil.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);
        String nomAffichage = req.getParameter("nomAffichage");
        String devise = req.getParameter("devise");

        try {
            utilisateurService.mettreAJourProfil(utilisateurId, nomAffichage, devise);

            // Mise à jour de la session pour refléter les nouveaux infos
            HttpSession session = req.getSession(false);
            session.setAttribute("utilisateurNom", nomAffichage);
            session.setAttribute("utilisateurDevise", devise != null ? devise.toUpperCase() : "CFA");

            resp.sendRedirect(req.getContextPath() + "/profil?succes=1");

        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/profil.jsp").forward(req, resp);
        }
    }

    private Long getUtilisateurId(HttpServletRequest req) {
        return (Long) req.getSession(false).getAttribute("utilisateurId");
    }
}