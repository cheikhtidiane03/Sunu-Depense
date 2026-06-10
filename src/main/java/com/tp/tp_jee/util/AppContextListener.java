package com.tp.tp_jee.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;


@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("=== Application MesDépenses démarrée ===");
        HibernateUtil.getSessionFactory();
        System.out.println("=== Hibernate initialisé avec succès ===");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("=== Arrêt de l'application - fermeture Hibernate ===");
        HibernateUtil.shutdown();
    }
}