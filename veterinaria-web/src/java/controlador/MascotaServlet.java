package controlador;

import dao.MascotaDAO;
import dao.UsuarioDAO;
import modelo.Mascota;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import util.Archivos;

@WebServlet("/admin/mascotas")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class MascotaServlet extends HttpServlet {

    private final MascotaDAO dao = new MascotaDAO();
    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("editar".equals(request.getParameter("accion"))) {
                Mascota m = dao.buscarPorId(leerId(request));
                if (m == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("mascotaEditar", m);
            }
            mostrarVista(request, response);
        } catch (SQLException e) {
            throw new ServletException("Error al consultar mascotas", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            if ("eliminar".equals(request.getParameter("accion"))) {
                eliminar(request, response);
            } else {
                guardar(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al guardar mascota", e);
        }
    }

    private void guardar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int id = leerId(request);
        Mascota anterior = null;
        if (id > 0) {
            anterior = dao.buscarPorId(id);
            if (anterior == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        Mascota m = new Mascota();
        m.setId(id);
        m.setNombre(texto(request.getParameter("nombre")));
        m.setEspecie(texto(request.getParameter("especie")));
        m.setRaza(texto(request.getParameter("raza")));
        m.setFoto(anterior != null ? anterior.getFoto() : null);

        String error = null;
        try {
            m.setFechaNacimiento(LocalDate.parse(request.getParameter("fecha")));
            if (m.getFechaNacimiento().isAfter(LocalDate.now())) {
                error = "La fecha de nacimiento no puede ser futura";
            }
        } catch (DateTimeParseException | NullPointerException e) {
            error = "Escribe una fecha válida";
        }

        try {
            m.setUsuarioId(Integer.parseInt(request.getParameter("usuario_id")));
        } catch (NumberFormatException e) {
            error = "Selecciona el dueño";
        }

        if (m.getNombre().isEmpty() || m.getEspecie().isEmpty()) {
            error = "El nombre y la especie son obligatorios";
        }

        Part foto = request.getPart("foto");
        if (Archivos.hayArchivo(foto) && !Archivos.esImagenValida(foto)) {
            error = "La foto debe ser JPG, PNG o WEBP y pesar máximo 2 MB";
        }

        if (error != null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", error);
            request.setAttribute("mascotaEditar", m);
            mostrarVista(request, response);
            return;
        }

        if (Archivos.hayArchivo(foto)) {
            m.setFoto(Archivos.guardar(foto));
        }

        if (anterior == null) {
            dao.insertar(m);
            request.getSession().setAttribute("mensaje", "Mascota agregada");
        } else {
            dao.actualizar(m);
            if (Archivos.hayArchivo(foto)) {
                Archivos.borrar(anterior.getFoto());
            }
            request.getSession().setAttribute("mensaje", "Mascota actualizada");
        }
        response.sendRedirect("mascotas");
    }

    private void eliminar(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Mascota m = dao.buscarPorId(leerId(request));
        if (m == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        dao.eliminar(m.getId());
        Archivos.borrar(m.getFoto());
        request.getSession().setAttribute("mensaje", "Mascota eliminada");
        response.sendRedirect("mascotas");
    }

    private void mostrarVista(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        request.setAttribute("mascotas", dao.listar());
        request.setAttribute("usuarios", usuarioDao.listar());
        request.getRequestDispatcher("/WEB-INF/vistas/mascotas.jsp").forward(request, response);
    }

    private int leerId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
