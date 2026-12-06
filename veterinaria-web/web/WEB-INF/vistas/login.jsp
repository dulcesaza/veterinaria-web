<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Inicio de sesión del panel de la veterinaria">
    <meta name="author" content="Equipo Veterinaria">
    <title>Login - Veterinaria</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
    <main class="caja-login">
        <h1>Iniciar Sesión</h1>

        <c:if test="${not empty error}">
            <p class="mensaje-error">${error}</p>
        </c:if>

        <form action="${pageContext.request.contextPath}/login" method="POST" class="form-login">
            <label for="correo">Correo:</label>
            <input type="email" id="correo" name="correo" value="<c:out value='${correo}'/>" required>

            <label for="contrasena">Contraseña:</label>
            <input type="password" id="contrasena" name="contrasena" required>

            <button type="submit">Entrar</button>
        </form>
    </main>
</body>
</html>
