<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes Catégories - MesDépenses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="app-body">

<nav class="navbar">
    <div class="nav-brand">
        <a href="${pageContext.request.contextPath}/dashboard">MesDépenses</a>
    </div>
    <div class="nav-links">
        <a href="${pageContext.request.contextPath}/dashboard"> Tableau de bord</a>
        <a href="${pageContext.request.contextPath}/depenses">Dépenses</a>
        <a href="${pageContext.request.contextPath}/categories" class="active">🏷Catégories</a>
        <a href="${pageContext.request.contextPath}/profil"> ${sessionScope.utilisateurNom}</a>
        <a href="${pageContext.request.contextPath}/auth/deconnexion" class="btn-logout">Déconnexion</a>
    </div>
</nav>

<main class="container">

    <div class="page-header">
        <h1> Mes Catégories</h1>
    </div>

    <!-- Messages -->
<%--    <c:if test="${param.succes != null}">--%>
<%--        <div class="alert alert-success"> Opération réussie !</div>--%>
<%--    </c:if>--%>
<%--    <c:if test="${not empty erreur}">--%>
<%--        <div class="alert alert-error">⚠ ${erreur}</div>--%>
<%--    </c:if>--%>

    <div class="two-col-layout">

        <!-- ===== FORMULAIRE AJOUT ===== -->
        <div class="form-card">
            <h2>➕ Nouvelle catégorie</h2>
            <form action="${pageContext.request.contextPath}/categories/creer" method="post">
                <div class="form-group">
                    <label for="nomNouvelle">Nom de la catégorie</label>
                    <input type="text" id="nomNouvelle" name="nom"
                           placeholder="Ex: Voyage, Éducation..." required maxlength="100">
                </div>
                <button type="submit" class="btn btn-primary">Créer</button>
            </form>
        </div>

        <!-- ===== LISTE DES CATÉGORIES ===== -->
        <div class="list-card">
            <h2>Vos catégories (${categories.size()})</h2>

<%--            <c:choose>--%>
<%--                <c:when test="${empty categories}">--%>
<%--                    <p class="empty-state">Aucune catégorie pour l'instant.</p>--%>
<%--                </c:when>--%>
<%--                <c:otherwise>--%>
<%--                    <c:forEach var="cat" items="${categories}">--%>
<%--                        <div class="category-item">--%>

<%--                            <!-- Formulaire de renommage inline -->--%>
<%--                            <form action="${pageContext.request.contextPath}/categories/renommer"--%>
<%--                                  method="post" class="rename-form">--%>
<%--                                <input type="hidden" name="id" value="${cat.id}">--%>
<%--                                <input type="text" name="nom" value="${cat.nom}"--%>
<%--                                       class="inline-input" required>--%>
<%--                                <button type="submit" class="btn btn-small btn-secondary"--%>
<%--                                        title="Renommer">✏️ Renommer</button>--%>
<%--                            </form>--%>

<%--                            <!-- Bouton suppression -->--%>
<%--                            <form action="${pageContext.request.contextPath}/categories/supprimer"--%>
<%--                                  method="post" style="display:inline;"--%>
<%--                                  onsubmit="return confirm('Supprimer la catégorie « ${cat.nom} » ?\nAttention : impossible si des dépenses l\'utilisent.');">--%>
<%--                                <input type="hidden" name="id" value="${cat.id}">--%>
<%--                                <button type="submit" class="btn btn-small btn-danger"--%>
<%--                                        title="Supprimer">🗑️</button>--%>
<%--                            </form>--%>

<%--                        </div>--%>
<%--                    </c:forEach>--%>
<%--                </c:otherwise>--%>
<%--            </c:choose>--%>
        </div>

    </div>

    <div class="info-box">
        ℹ️ <strong>Note :</strong> Vous ne pouvez pas supprimer une catégorie
        si des dépenses l'utilisent encore. Reclassez d'abord les dépenses concernées.
    </div>

</main>
</body>
</html>