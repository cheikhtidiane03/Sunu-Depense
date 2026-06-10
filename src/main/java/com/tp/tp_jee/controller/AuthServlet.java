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
import java.util.Optional;


@WebServlet(urlPatterns = {
        "/auth/connexion",
        "/auth/connexion-submit",
        "/auth/inscription",
        "/auth/inscription-submit",
        "/auth/deconnexion"
})
public class AuthServlet extends HttpServlet {

    private UtilisateurService utilisateurService;

    @Override
    public void init() {
        this.utilisateurService = ServiceFactory.getUtilisateurService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String uri = req.getRequestURI();

        if (uri.endsWith("/connexion")) {
            req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);

        } else if (uri.endsWith("/inscription")) {
            req.getRequestDispatcher("/WEB-INF/views/auth/inscription.jsp").forward(req, resp);

        } else if (uri.endsWith("/deconnexion")) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/auth/connexion");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String uri = req.getRequestURI();

        if (uri.endsWith("/connexion-submit")) {
            traiterConnexion(req, resp);
        } else if (uri.endsWith("/inscription-submit")) {
            traiterInscription(req, resp);
        }
    }

    private void traiterConnexion(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");

        try {
            Optional<Utilisateur> optUtilisateur = utilisateurService.connecter(email, motDePasse);

            if (optUtilisateur.isPresent()) {
                Utilisateur utilisateur = optUtilisateur.get();

                HttpSession session = req.getSession(true);
                session.setAttribute("utilisateurId", utilisateur.getId());
                session.setAttribute("utilisateurNom", utilisateur.getNomAffichage());
                session.setAttribute("utilisateurDevise", utilisateur.getDevise());
                session.setMaxInactiveInterval(30 * 60); // 30 minutes

                resp.sendRedirect(req.getContextPath() + "/dashboard");
            } else {
                req.setAttribute("erreur", "Email ou mot de passe incorrect.");
                req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
            }

        } catch (Exception e) {
            req.setAttribute("erreur", "Une erreur est survenue. Veuillez réessayer.");
            req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
        }
    }

    private void traiterInscription(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String motDePasse = req.getParameter("motDePasse");
        String confirmation = req.getParameter("confirmation");
        String nomAffichage = req.getParameter("nomAffichage");

        if (!motDePasse.equals(confirmation)) {
            req.setAttribute("erreur", "Les mots de passe ne correspondent pas.");
            req.getRequestDispatcher("/WEB-INF/views/auth/inscription.jsp").forward(req, resp);
            return;
        }

        try {
            Utilisateur utilisateur = utilisateurService.inscrire(email, motDePasse, nomAffichage);

            HttpSession session = req.getSession(true);
            session.setAttribute("utilisateurId", utilisateur.getId());
            session.setAttribute("utilisateurNom", utilisateur.getNomAffichage());
            session.setAttribute("utilisateurDevise", utilisateur.getDevise());
            session.setMaxInactiveInterval(30 * 60);

            resp.sendRedirect(req.getContextPath() + "/dashboard");

        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/inscription.jsp").forward(req, resp);

        } catch (Exception e) {
            req.setAttribute("erreur", "Erreur lors de l'inscription. Veuillez réessayer.");
            req.getRequestDispatcher("/WEB-INF/views/auth/inscription.jsp").forward(req, resp);
        }
    }
}