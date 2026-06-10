<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Connexion - MesDépenses</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth-body">

<div class="auth-container">
    <div class="auth-card">

        <div class="auth-header">
            <h1>💰 MesDépenses</h1>
            <p>Connectez-vous à votre compte</p>
        </div>

<%--        <!-- Message d'erreur -->--%>
<%--        <c:if test="${not empty erreur}">--%>
<%--            <div class="alert alert-error"> ${erreur}</div>--%>
<%--        </c:if>--%>

        <form action="${pageContext.request.contextPath}/auth/connexion-submit"
              method="post" class="auth-form">

            <div class="form-group">
                <label for="email">Email</label>
                <input type="email" id="email" name="email"
                       placeholder="votre@email.com" required autocomplete="email">
            </div>

            <div class="form-group">
                <label for="motDePasse">Mot de passe</label>
                <input type="password" id="motDePasse" name="motDePasse"
                       placeholder="••••••••" required autocomplete="current-password">
            </div>

            <button type="submit" class="btn btn-primary btn-full">
                Se connecter
            </button>
        </form>

        <div class="auth-footer">
            <p>Pas encore de compte ?
                <a href="${pageContext.request.contextPath}/auth/inscription">S'inscrire</a>
            </p>
        </div>

    </div>
</div>

</body>
</html>