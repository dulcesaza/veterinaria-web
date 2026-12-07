<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Página no encontrada">
    <title>Error 404 - Veterinaria</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
    <main class="caja-login pagina-error">
        <p class="codigo-error">404</p>
        <h1>Página no encontrada</h1>
        <p>La página que buscas no existe o fue movida.</p>
        <a href="${pageContext.request.contextPath}/" class="btn">Ir al inicio</a>
    </main>
</body>
</html>
