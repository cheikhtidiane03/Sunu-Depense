package com.tp.tp_jee.filter;


import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final String[] PAGES_PUBLIQUES = {
            "/auth/connexion",
            "/auth/inscription",
            "/auth/connexion-submit",
            "/auth/inscription-submit"
    };

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();

        String chemin = uri.substring(contextPath.length());

        if (chemin.startsWith("/css/") || chemin.startsWith("/js/")
                || chemin.startsWith("/images/")) {
            chain.doFilter(request, response);
            return;
        }

        for (String pagePublique : PAGES_PUBLIQUES) {
            if (chemin.equals(pagePublique) || chemin.startsWith(pagePublique)) {
                chain.doFilter(request, response);
                return;
            }
        }

        HttpSession session = req.getSession(false);
        boolean estConnecte = (session != null && session.getAttribute("utilisateurId") != null);

        if (estConnecte) {
            chain.doFilter(request, response);
        } else {
            resp.sendRedirect(contextPath + "/auth/connexion");
        }
    }
}