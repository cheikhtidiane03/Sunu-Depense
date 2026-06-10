<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${pageTitle != null ? pageTitle : 'Gestion des Dépenses'}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<!-- ===== NAVIGATION ===== -->
<nav class="navbar">
    <div class="nav-brand">
        <a href="${pageContext.request.contextPath}/dashboard">MesDépenses</a>
    </div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/dashboard"
           class="${pageSection == 'dashboard' ? 'active' : ''}">Tableau de bord</a>
        <a href="${pageContext.request.contextPath}/depenses"
           class="${pageSection == 'depenses' ? 'active' : ''}">Dépenses</a>
        <a href="${pageContext.request.contextPath}/categories"
           class="${pageSection == 'categories' ? 'active' : ''}">🏷Catégories</a>
        <a href="${pageContext.request.contextPath}/profil"
           class="${pageSection == 'profil' ? 'active' : ''}">${sessionScope.utilisateurNom}</a>
        <a href="${pageContext.request.contextPath}/auth/deconnexion" class="btn-logout">Déconnexion</a>
    </div>
</nav>


<footer class="footer">
    <p>Gestion des Dépenses Personnelles &copy; 2026 | Devise : ${sessionScope.utilisateurDevise}</p>
</footer>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>