package api;

import dao.UsuarioDAO;
import modelo.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.JwtUtil;

@WebServlet({"/api/login", "/api/registro"})
public class ApiAuthServlet extends ApiBase {

    private final UsuarioDAO dao = new UsuarioDAO();

    private static class Datos {
        String nombre;
        String correo;
        String contrasena;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Datos datos = leerJson(request, Datos.class);
        if (datos == null || vacio(datos.correo) || vacio(datos.contrasena)) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Escribe tu correo y contraseña");
            return;
        }

        try {
            if (request.getServletPath().equals("/api/registro")) {
                registrar(datos, response);
            } else {
                login(datos, response);
            }
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error en el servidor");
        }
    }

    private void login(Datos datos, HttpServletResponse response) throws SQLException, IOException {
        Usuario u = dao.autenticar(datos.correo.trim(), datos.contrasena);
        if (u == null) {
            error(response, HttpServletResponse.SC_UNAUTHORIZED, "Correo o contraseña incorrectos");
            return;
        }
        responder(response, HttpServletResponse.SC_OK, respuesta(u));
    }

    private void registrar(Datos datos, HttpServletResponse response) throws SQLException, IOException {
        String correo = datos.correo.trim();

        if (vacio(datos.nombre) || datos.nombre.trim().length() < 3) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El nombre debe tener al menos 3 letras");
            return;
        }
        if (!correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El correo no es válido");
            return;
        }
        if (datos.contrasena.length() < 6) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres");
            return;
        }
        if (dao.existeCorreo(correo)) {
            error(response, HttpServletResponse.SC_CONFLICT, "Ese correo ya está registrado");
            return;
        }

        Usuario u = new Usuario();
        u.setNombre(datos.nombre.trim());
        u.setCorreo(correo);
        u.setContrasena(datos.contrasena);
        u.setRol(Usuario.ROL_CLIENTE);
        u.setId(dao.insertar(u));
        u.setContrasena(null);

        responder(response, HttpServletResponse.SC_CREATED, respuesta(u));
    }

    private Map<String, Object> respuesta(Usuario u) {
        return Map.of(
                "token", JwtUtil.generar(u),
                "usuario", Map.of("id", u.getId(), "nombre", u.getNombre(), "rol", u.getRol()));
    }
}
