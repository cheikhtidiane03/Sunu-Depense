package com.tp.tp_jee.controller;

import com.tp.tp_jee.model.Depense;
import com.tp.tp_jee.model.Categorie;
import com.tp.tp_jee.model.Utilisateur;
import com.tp.tp_jee.service.CategorieService;
import com.tp.tp_jee.service.DepenseService;
import com.tp.tp_jee.service.UtilisateurService;
import com.tp.tp_jee.util.ServiceFactory;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;


@WebServlet(urlPatterns = {
        "/depenses",
        "/depenses/nouveau",
        "/depenses/creer",
        "/depenses/modifier",
        "/depenses/editer",
        "/depenses/supprimer"
})
public class DepenseServlet extends HttpServlet {

    private DepenseService depenseService;
    private CategorieService categorieService;
    private UtilisateurService utilisateurService;

    private static final int TAILLE_PAGE = 10;

    @Override
    public void init() {
        this.depenseService = ServiceFactory.getDepenseService();
        this.categorieService = ServiceFactory.getCategorieService();
        this.utilisateurService = ServiceFactory.getUtilisateurService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String uri = req.getRequestURI();

        if (uri.endsWith("/depenses")) {
            afficherListe(req, resp);
        } else if (uri.endsWith("/nouveau")) {
            afficherFormulaireAjout(req, resp);
        } else if (uri.endsWith("/modifier")) {
            afficherFormulaireModification(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String uri = req.getRequestURI();

        if (uri.endsWith("/creer")) {
            traiterCreation(req, resp);
        } else if (uri.endsWith("/editer")) {
            traiterModification(req, resp);
        } else if (uri.endsWith("/supprimer")) {
            traiterSuppression(req, resp);
        }
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);

        String motCle = req.getParameter("motCle");
        String catIdStr = req.getParameter("categorieId");
        String dateDebutStr = req.getParameter("dateDebut");
        String dateFinStr = req.getParameter("dateFin");
        String montantMinStr = req.getParameter("montantMin");
        String montantMaxStr = req.getParameter("montantMax");
        String triPar = req.getParameter("triPar");
        String ordre = req.getParameter("ordre");
        String pageStr = req.getParameter("page");

        Long categorieId = parseLong(catIdStr);
        LocalDate dateDebut = parseDate(dateDebutStr);
        LocalDate dateFin = parseDate(dateFinStr);
        BigDecimal montantMin = parseBigDecimal(montantMinStr);
        BigDecimal montantMax = parseBigDecimal(montantMaxStr);
        int page = (pageStr != null && !pageStr.isBlank()) ? Integer.parseInt(pageStr) : 1;
        if (page < 1) page = 1;

        if (triPar == null) triPar = "dateDepense";
        if (ordre == null) ordre = "DESC";

        List<Depense> depenses = depenseService.listerDepenses(
                utilisateurId, motCle, categorieId, dateDebut, dateFin,
                montantMin, montantMax, triPar, ordre, page, TAILLE_PAGE);

        long total = depenseService.compterDepenses(
                utilisateurId, motCle, categorieId, dateDebut, dateFin, montantMin, montantMax);

        int totalPages = (int) Math.ceil((double) total / TAILLE_PAGE);

        List<Categorie> categories = categorieService.listerCategories(utilisateurId);

        req.setAttribute("depenses", depenses);
        req.setAttribute("categories", categories);
        req.setAttribute("pageActuelle", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalResultats", total);
        req.setAttribute("devise", getDevise(req));

        req.setAttribute("motCle", motCle);
        req.setAttribute("categorieIdFiltre", categorieId);
        req.setAttribute("dateDebut", dateDebutStr);
        req.setAttribute("dateFin", dateFinStr);
        req.setAttribute("triPar", triPar);
        req.setAttribute("ordre", ordre);

        req.getRequestDispatcher("/WEB-INF/views/depenses/liste.jsp").forward(req, resp);
    }

    private void afficherFormulaireAjout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);
        List<Categorie> categories = categorieService.listerCategories(utilisateurId);

        req.setAttribute("categories", categories);
        req.setAttribute("devise", getDevise(req));
        req.setAttribute("dateAujourdhui", LocalDate.now().toString());
        req.setAttribute("moyensPaiement", Depense.MoyenPaiement.values());

        req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);
    }

    private void afficherFormulaireModification(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);
        Long depenseId = parseLong(req.getParameter("id"));

        if (depenseId == null) {
            resp.sendRedirect(req.getContextPath() + "/depenses");
            return;
        }

        try {
            Depense depense = depenseService.trouverParId(depenseId, utilisateurId);
            List<Categorie> categories = categorieService.listerCategories(utilisateurId);

            req.setAttribute("depense", depense);
            req.setAttribute("categories", categories);
            req.setAttribute("devise", getDevise(req));
            req.setAttribute("moyensPaiement", Depense.MoyenPaiement.values());

            req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);

        } catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath() + "/depenses");
        }
    }

    private void traiterCreation(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);

        try {
            BigDecimal montant = new BigDecimal(req.getParameter("montant"));
            LocalDate date = LocalDate.parse(req.getParameter("date"));
            String description = req.getParameter("description");
            Long categorieId = Long.parseLong(req.getParameter("categorieId"));
            String lieu = req.getParameter("lieu");
            String moyenPaiement = req.getParameter("moyenPaiement");

            Utilisateur utilisateur = utilisateurService.trouverParId(utilisateurId)
                    .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé."));

            depenseService.ajouterDepense(montant, date, description,
                    categorieId, utilisateur, lieu, moyenPaiement);

            resp.sendRedirect(req.getContextPath() + "/depenses?succes=ajout");

        } catch (IllegalArgumentException e) {
            Long utilisateurId2 = getUtilisateurId(req);
            List<Categorie> categories = categorieService.listerCategories(utilisateurId2);
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("categories", categories);
            req.setAttribute("devise", getDevise(req));
            req.setAttribute("moyensPaiement", Depense.MoyenPaiement.values());
            req.getRequestDispatcher("/WEB-INF/views/depenses/formulaire.jsp").forward(req, resp);
        }
    }

    private void traiterModification(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long utilisateurId = getUtilisateurId(req);

        try {
            Long depenseId = Long.parseLong(req.getParameter("id"));
            BigDecimal montant = new BigDecimal(req.getParameter("montant"));
            LocalDate date = LocalDate.parse(req.getParameter("date"));
            String description = req.getParameter("description");
            Long categorieId = Long.parseLong(req.getParameter("categorieId"));
            String lieu = req.getParameter("lieu");
            String moyenPaiement = req.getParameter("moyenPaiement");

            depenseService.modifierDepense(depenseId, montant, date, description,
                    categorieId, utilisateurId, lieu, moyenPaiement);

            resp.sendRedirect(req.getContextPath() + "/depenses?succes=modification");

        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/depenses");
        }
    }

    private void traiterSuppression(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        Long utilisateurId = getUtilisateurId(req);
        Long depenseId = parseLong(req.getParameter("id"));

        if (depenseId != null) {
            try {
                depenseService.supprimerDepense(depenseId, utilisateurId);
            } catch (IllegalArgumentException e) {
            }
        }

        resp.sendRedirect(req.getContextPath() + "/depenses?succes=suppression");
    }

    private Long getUtilisateurId(HttpServletRequest req) {
        return (Long) req.getSession(false).getAttribute("utilisateurId");
    }

    private String getDevise(HttpServletRequest req) {
        return (String) req.getSession(false).getAttribute("utilisateurDevise");
    }

    private Long parseLong(String val) {
        try {
            return (val != null && !val.isBlank()) ? Long.parseLong(val) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private LocalDate parseDate(String val) {
        try {
            return (val != null && !val.isBlank()) ? LocalDate.parse(val) : null;
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String val) {
        try {
            return (val != null && !val.isBlank()) ? new BigDecimal(val) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
