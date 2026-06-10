package com.tp.tp_jee.controller;

import com.tp.tp_jee.model.Categorie;
import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.service.CategorieService;
import com.tp.tp_jee.service.UtilisateurService;
import com.tp.tp_jee.util.ServiceFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;


@WebServlet(urlPatterns = {
        "/categories",
        "/categories/creer",
        "/categories/renommer",
        "/categories/supprimer"
})
public class CategorieServlet extends HttpServlet {

    private CategorieService categorieService;
    private UtilisateurService utilisateurService;

    @Override
    public void init() {
        this.categorieService = ServiceFactory.getCategorieService();
        this.utilisateurService = ServiceFactory.getUtilisateurService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);
        List<Categorie> categories = categorieService.listerCategories(utilisateurId);

        req.setAttribute("categories", categories);
        req.getRequestDispatcher("/WEB-INF/views/categories/liste.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String uri = req.getRequestURI();

        if (uri.endsWith("/creer")) {
            traiterCreation(req, resp);
        } else if (uri.endsWith("/renommer")) {
            traiterRenommage(req, resp);
        } else if (uri.endsWith("/supprimer")) {
            traiterSuppression(req, resp);
        }
    }

    private void traiterCreation(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);
        String nom = req.getParameter("nom");

        try {
            Utilisateur utilisateur = utilisateurService.trouverParId(utilisateurId)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé."));

            categorieService.creerCategorie(nom, utilisateur);
            resp.sendRedirect(req.getContextPath() + "/categories?succes=ajout");

        } catch (IllegalArgumentException e) {
            afficherListeAvecErreur(req, resp, e.getMessage(), utilisateurId);
        }
    }

    private void traiterRenommage(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);

        try {
            Long categorieId = Long.parseLong(req.getParameter("id"));
            String nouveauNom = req.getParameter("nom");

            categorieService.renommerCategorie(categorieId, nouveauNom, utilisateurId);
            resp.sendRedirect(req.getContextPath() + "/categories?succes=modification");

        } catch (IllegalArgumentException e) {
            afficherListeAvecErreur(req, resp, e.getMessage(), utilisateurId);
        }
    }

    private void traiterSuppression(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);

        try {
            Long categorieId = Long.parseLong(req.getParameter("id"));
            categorieService.supprimerCategorie(categorieId, utilisateurId);
            resp.sendRedirect(req.getContextPath() + "/categories?succes=suppression");

        } catch (IllegalStateException e) {
            afficherListeAvecErreur(req, resp, e.getMessage(), utilisateurId);
        } catch (IllegalArgumentException e) {
            afficherListeAvecErreur(req, resp, e.getMessage(), utilisateurId);
        }
    }


    private void afficherListeAvecErreur(HttpServletRequest req, HttpServletResponse resp,
                                         String erreur, Long utilisateurId)
            throws ServletException, IOException {

        List<Categorie> categories = categorieService.listerCategories(utilisateurId);
        req.setAttribute("categories", categories);
        req.setAttribute("erreur", erreur);
        req.getRequestDispatcher("/WEB-INF/views/categories/liste.jsp").forward(req, resp);
    }

    private Long getUtilisateurId(HttpServletRequest req) {
        return (Long) req.getSession(false).getAttribute("utilisateurId");
    }
}