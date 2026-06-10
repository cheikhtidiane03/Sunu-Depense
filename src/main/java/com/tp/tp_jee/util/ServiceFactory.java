package com.tp.tp_jee.util;


import com.tp.tp_jee.repository.CategorieRepository;
import com.tp.tp_jee.repository.DepenseRepository;
import com.tp.tp_jee.repository.UtilisateurRepository;
import com.tp.tp_jee.service.CategorieService;
import com.tp.tp_jee.service.DashboardService;
import com.tp.tp_jee.service.DepenseService;
import com.tp.tp_jee.service.UtilisateurService;

public class ServiceFactory {

    private static final UtilisateurRepository utilisateurRepo = new UtilisateurRepository();
    private static final CategorieRepository categorieRepo = new CategorieRepository();
    private static final DepenseRepository depenseRepo = new DepenseRepository();

    private static final UtilisateurService utilisateurService =
            new UtilisateurService(utilisateurRepo, categorieRepo);

    private static final CategorieService categorieService =
            new CategorieService(categorieRepo);

    private static final DepenseService depenseService =
            new DepenseService(depenseRepo, categorieRepo);

    private static final DashboardService dashboardService =
            new DashboardService(depenseService);

    private ServiceFactory() {}

    public static UtilisateurService getUtilisateurService() {
        return utilisateurService;
    }

    public static CategorieService getCategorieService() {
        return categorieService;
    }

    public static DepenseService getDepenseService() {
        return depenseService;
    }

    public static DashboardService getDashboardService() {
        return dashboardService;
    }
}