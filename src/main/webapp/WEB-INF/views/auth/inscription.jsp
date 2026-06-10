<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Inscription - MesDépenses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-body">

<div class="auth-container">
    <div class="auth-card">

        <div class="auth-header">
            <h1>MesDépenses</h1>
            <p>Créez votre compte gratuitement</p>
        </div>

<%--        <c:if test="${not empty erreur}">--%>
<%--            <div class="alert alert-error">${erreur}</div>--%>
<%--        </c:if>--%>

        <form action="${pageContext.request.contextPath}/auth/inscription-submit"
              method="post" class="auth-form">

            <div class="form-group">
                <label for="nomAffichage">Nom d'affichage</label>
                <input type="text" id="nomAffichage" name="nomAffichage"
                       placeholder="Jean Dupont" required>
            </div>

            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email"
                       placeholder="votre@email.com" required>
            </div>

            <div class="form-group">
                <label for="motDePasse">Mot de passe (6 caractères min.)</label>
                <input type="password" id="motDePasse" name="motDePasse"
                       placeholder="••••••••" required minlength="6">
            </div>

            <div class="form-group">
                <label for="confirmation">Confirmer le mot de passe</label>
                <input type="password" id="confirmation" name="confirmation"
                       placeholder="••••••••" required minlength="6">
            </div>

            <button type="submit" class="btn btn-primary btn-full">
                Créer mon compte
            </button>
        </form>

        <div class="auth-footer">
            <p>Déjà un compte ?
                <a href="${pageContext.request.contextPath}/auth/connexion">Se connecter</a>
            </p>
        </div>

    </div>
</div>

</body>
</html>