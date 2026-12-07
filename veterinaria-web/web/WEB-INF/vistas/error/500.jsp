<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page isErrorPage="true"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Error del servidor">
    <title>Error 500 - Veterinaria</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body class="pagina-login">
    <main class="caja-login pagina-error">
        <p class="codigo-error">500</p>
        <h1>Error del servidor</h1>
        <p>Ocurrió un problema inesperado. Intenta de nuevo más tarde.</p>
        <a href="${pageContext.request.contextPath}/" class="btn">Ir al inicio</a>
    </main>
</body>
</html>
