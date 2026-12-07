<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="description" content="Administración de mascotas de la veterinaria">
    <meta name="author" content="Equipo Veterinaria">
    <title>Admin - Mascotas</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
    <header class="barra-admin">
        <h1>Gestión de Mascotas</h1>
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
        <c:if test="${not empty requestScope.error}">
            <p class="mensaje-error">${requestScope.error}</p>
        </c:if>

        <c:set var="editando" value="${mascotaEditar.id > 0}"/>

        <section>
            <h3>${editando ? 'Editar Mascota' : 'Agregar Nueva Mascota'}</h3>

            <form action="mascotas" method="POST" enctype="multipart/form-data">
                <c:if test="${editando}">
                    <input type="hidden" name="id" value="${mascotaEditar.id}">
                </c:if>

                <label for="nombre">Nombre:</label>
                <input type="text" id="nombre" name="nombre" value="<c:out value='${mascotaEditar.nombre}'/>" maxlength="50" required>

                <label for="especie">Especie:</label>
                <input type="text" id="especie" name="especie" value="<c:out value='${mascotaEditar.especie}'/>" maxlength="30" required>

                <label for="raza">Raza:</label>
                <input type="text" id="raza" name="raza" value="<c:out value='${mascotaEditar.raza}'/>" maxlength="50">

                <label for="fecha">Fecha Nac:</label>
                <input type="date" id="fecha" name="fecha" value="${mascotaEditar.fechaNacimiento}" required>

                <label for="usuario_id">Dueño:</label>
                <select id="usuario_id" name="usuario_id" required>
                    <option value="">-- Selecciona --</option>
                    <c:forEach var="u" items="${usuarios}">
                        <c:if test="${u.rol == 'cliente'}">
                            <option value="${u.id}" ${u.id == mascotaEditar.usuarioId ? 'selected' : ''}><c:out value="${u.nombre}"/></option>
                        </c:if>
                    </c:forEach>
                </select>

                <label for="foto">Foto:</label>
                <input type="file" id="foto" name="foto" accept="image/jpeg,image/png,image/webp">

                <c:if test="${not empty mascotaEditar.foto}">
                    <img src="${pageContext.request.contextPath}/imagenes/${mascotaEditar.foto}" alt="Foto actual de <c:out value='${mascotaEditar.nombre}'/>" class="miniatura">
                </c:if>

                <button type="submit">${editando ? 'Actualizar Mascota' : 'Guardar Mascota'}</button>
                <c:if test="${editando}">
                    <a href="mascotas" class="btn-cancelar">Cancelar</a>
                </c:if>
            </form>
        </section>

        <section>
            <h3>Lista de Mascotas</h3>
            <table>
                <thead>
                    <tr>
                        <th>Foto</th>
                        <th>Nombre</th>
                        <th>Especie</th>
                        <th>Dueño</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="m" items="${mascotas}">
                        <tr>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty m.foto}">
                                        <img src="${pageContext.request.contextPath}/imagenes/${m.foto}" alt="Foto de <c:out value='${m.nombre}'/>" class="miniatura">
                                    </c:when>
                                    <c:otherwise>Sin foto</c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${m.nombre}"/></td>
                            <td><c:out value="${m.especie}"/> <c:if test="${not empty m.raza}">(<c:out value="${m.raza}"/>)</c:if></td>
                            <td><c:out value="${m.nombreDueno}"/></td>
                            <td class="acciones">
                                <a href="mascotas?accion=editar&id=${m.id}">Editar</a> |
                                <button type="button" class="btn-link btn-ficha"
                                        data-nombre="<c:out value='${m.nombre}'/>"
                                        data-especie="<c:out value='${m.especie}'/>"
                                        data-raza="<c:out value='${m.raza}'/>"
                                        data-fecha="${m.fechaNacimiento}"
                                        data-dueno="<c:out value='${m.nombreDueno}'/>">Imprimir</button> |
                                <form action="mascotas" method="POST" class="form-eliminar">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="id" value="${m.id}">
                                    <button type="submit" class="btn-link">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty mascotas}">
                        <tr>
                            <td colspan="5">No hay mascotas registradas.</td>
                        </tr>
                    </c:if>
                </tbody>
            </table>
        </section>

        <div class="ir-mascotas">
            <a href="servicios" class="btn">Ir a Servicios</a>
        </div>
    </main>

    <script src="${pageContext.request.contextPath}/js/admin.js"></script>
</body>
</html>
