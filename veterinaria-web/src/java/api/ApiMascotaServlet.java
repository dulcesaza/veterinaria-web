package api;

import dao.MascotaDAO;
import modelo.Mascota;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import util.Archivos;

@WebServlet("/api/mascotas")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024)
public class ApiMascotaServlet extends ApiBase {

    private final MascotaDAO dao = new MascotaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<Map<String, Object>> lista = dao.listarPorUsuario(usuarioId(request)).stream()
                    .map(this::aMapa)
                    .collect(Collectors.toList());
            responder(response, HttpServletResponse.SC_OK, lista);
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al consultar tus mascotas");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        Mascota m = new Mascota();
        m.setNombre(request.getParameter("nombre"));
        m.setEspecie(request.getParameter("especie"));
        m.setRaza(request.getParameter("raza"));
        m.setUsuarioId(usuarioId(request));

        if (vacio(m.getNombre()) || vacio(m.getEspecie())) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "El nombre y la especie son obligatorios");
            return;
        }

        try {
            m.setFechaNacimiento(LocalDate.parse(request.getParameter("fecha")));
        } catch (DateTimeParseException | NullPointerException e) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "La fecha de nacimiento no es válida");
            return;
        }
        if (m.getFechaNacimiento().isAfter(LocalDate.now())) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "La fecha de nacimiento no puede ser futura");
            return;
        }

        Part foto = request.getPart("foto");
        if (Archivos.hayArchivo(foto)) {
            if (!Archivos.esImagenValida(foto)) {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "La foto debe ser JPG, PNG o WEBP y pesar máximo 2 MB");
                return;
            }
            m.setFoto(Archivos.guardar(foto));
        }

        try {
            m.setId(dao.insertar(m));
            responder(response, HttpServletResponse.SC_CREATED, aMapa(m));
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo guardar la mascota");
        }
    }

    private Map<String, Object> aMapa(Mascota m) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("id", m.getId());
        mapa.put("nombre", m.getNombre());
        mapa.put("especie", m.getEspecie());
        mapa.put("raza", m.getRaza());
        mapa.put("fechaNacimiento", m.getFechaNacimiento() != null ? m.getFechaNacimiento().toString() : null);
        mapa.put("foto", m.getFoto());
        return mapa;
    }
}
