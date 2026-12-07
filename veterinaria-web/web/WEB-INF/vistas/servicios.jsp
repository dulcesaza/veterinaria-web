<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Administración de servicios de la veterinaria">
    <meta name="author" content="Equipo Veterinaria">
    <title>Admin - Servicios</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="barra-admin">
        <h1>Administración de Servicios</h1>
        <div class="sesion">
            <span>Hola, <c:out value="${sessionScope.usuarioLogueado.nombre}"/></span>
            <form action="${pageContext.request.contextPath}/logout" method="POST" class="form-logout">
                <button type="submit">Cerrar sesión</button>
            </form>
        </div>
    </header>

    <main class="contenido-admin">
        <c:if test="${not empty sessionScope.mensaje}">
            <p class="mensaje-exito">${sessionScope.mensaje}</p>
            <c:remove var="mensaje" scope="session"/>
        </c:if>
        <c:if test="${not empty sessionScope.error}">
            <p class="mensaje-error">${sessionScope.error}</p>
            <c:remove var="error" scope="session"/>
        </c:if>
        <c:if test="${not empty requestScope.error}">
            <p class="mensaje-error">${requestScope.error}</p>
        </c:if>

        <section>
            <c:choose>
                <c:when test="${not empty servicioEditar}">
                    <h3>Editar Servicio</h3>
                </c:when>
                <c:otherwise>
                    <h3>Agregar Nuevo Servicio</h3>
                </c:otherwise>
            </c:choose>

            <form action="servicios" method="POST">
                <c:if test="${not empty servicioEditar}">
                    <input type="hidden" name="id" value="${servicioEditar.id}">
                </c:if>
                <label for="nombre">Nombre:</label>
                <input type="text" id="nombre" name="nombre" value="<c:out value='${servicioEditar.nombre}'/>" maxlength="50" required>
                <label for="precio">Precio:</label>
                <input type="number" id="precio" name="precio" step="0.01" min="0" value="${servicioEditar.precio}" required>
                <button type="submit">${empty servicioEditar ? 'Guardar Servicio' : 'Actualizar Servicio'}</button>
                <c:if test="${not empty servicioEditar}">
                    <a href="servicios" class="btn-cancelar">Cancelar</a>
                </c:if>
            </form>
        </section>

        <section>
            <h3>Lista de Servicios</h3>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nombre</th>
                        <th>Precio</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="s" items="${servicios}">
                        <tr>
                            <td>${s.id}</td>
                            <td><c:out value="${s.nombre}"/></td>
                            <td><fmt:formatNumber value="${s.precio}" type="currency" currencySymbol="$"/></td>
                            <td class="acciones">
                                <a href="servicios?accion=editar&id=${s.id}">Editar</a> | 
                                <form action="servicios" method="POST" class="form-eliminar">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="id" value="${s.id}">
                                    <button type="submit" class="btn-link">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty servicios}">
                        <tr>
                            <td colspan="4">No hay servicios registrados.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </section>
        
        <div class="ir-mascotas">
            <a href="mascotas" class="btn">
                🐾 Ir a Gestión de Mascotas
            </a>
        </div>
    </main>

    <script src="${pageContext.request.contextPath}/js/admin.js"></script>
</body>
</html>
