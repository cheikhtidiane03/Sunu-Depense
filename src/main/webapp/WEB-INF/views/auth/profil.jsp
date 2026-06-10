<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mon Profil - MesDépenses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="app-body">

<nav class="navbar">
    <div class="nav-brand">
        <a href="${pageContext.request.contextPath}/dashboard">💰 MesDépenses</a>
    </div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/dashboard">📊 Tableau de bord</a>
        <a href="${pageContext.request.contextPath}/depenses">Dépenses</a>
        <a href="${pageContext.request.contextPath}/categories"> Catégories</a>
        <a href="${pageContext.request.contextPath}/profil" class="active">Mon Profil</a>
        <a href="${pageContext.request.contextPath}/auth/deconnexion" class="btn-logout">Déconnexion</a>
    </div>
</nav>

<main class="container">
    <div class="page-header">
        <h1>Mon Profil</h1>
    </div>

<%--    <c:if test="${param.succes == '1'}">--%>
<%--        <div class="alert alert-success">Profil mis à jour avec succès !</div>--%>
<%--    </c:if>--%>
<%--    <c:if test="${not empty erreur}">--%>
<%--        <div class="alert alert-error">⚠${erreur}</div>--%>
<%--    </c:if>--%>

    <div class="form-card form-card-narrow">
        <form action="${pageContext.request.contextPath}/profil/modifier" method="post" class="main-form">

            <div class="form-group">
                <label>Email (non modifiable)</label>
                <input type="email" value="${utilisateur.email}" disabled class="disabled">
            </div>

            <div class="form-group">
                <label for="nomAffichage">Nom d'affichage</label>
                <input type="text" id="nomAffichage" name="nomAffichage"
                       value="${utilisateur.nomAffichage}" required>
            </div>

            <div class="form-group">
                <label for="devise">Devise par défaut</label>
                <select id="devise" name="devise">
                    <option value="CFA"  ${utilisateur.devise == 'CFA'  ? 'selected' : ''}>CFA (Franc CFA)</option>
                    <option value="EUR"  ${utilisateur.devise == 'EUR'  ? 'selected' : ''}>EUR (Euro)</option>
                    <option value="USD"  ${utilisateur.devise == 'USD'  ? 'selected' : ''}>USD (Dollar américain)</option>
                    <option value="GBP"  ${utilisateur.devise == 'GBP'  ? 'selected' : ''}>GBP (Livre sterling)</option>
                    <option value="MAD"  ${utilisateur.devise == 'MAD'  ? 'selected' : ''}>MAD (Dirham marocain)</option>
                </select>
            </div>

            <div class="info-box">
                 Membre depuis : ${utilisateur.dateCreation}
            </div>

            <div class="form-actions">
                <button type="submit" class="btn btn-primary">Enregistrer</button>
            </div>

        </form>
    </div>

</main>
</body>
</html>