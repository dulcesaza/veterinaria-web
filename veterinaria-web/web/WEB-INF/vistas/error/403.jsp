<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Acceso denegado">
    <title>Error 403 - Veterinaria</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
    <main class="caja-login pagina-error">
        <p class="codigo-error">403</p>
        <h1>Acceso denegado</h1>
        <p>No tienes permiso para entrar a esta sección.</p>
        <a href="${pageContext.request.contextPath}/" class="btn">Ir al inicio</a>
    </main>
</body>
</html>
