package api;

import dao.CitaDAO;
import dao.MascotaDAO;
import dao.ServicioDAO;
import modelo.Cita;
import modelo.Mascota;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/api/citas", "/api/citas/*"})
public class ApiCitaServlet extends ApiBase {

    private final CitaDAO dao = new CitaDAO();
    private final MascotaDAO mascotaDao = new MascotaDAO();
    private final ServicioDAO servicioDao = new ServicioDAO();

    private static class DatosCita {
        int mascotaId;
        int servicioId;
        String fecha;
        String hora;
        String notas;
        String estado;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            List<Map<String, Object>> lista = dao.listarPorUsuario(usuarioId(request)).stream()
                    .map(this::aMapa)
                    .collect(Collectors.toList());
            responder(response, HttpServletResponse.SC_OK, lista);
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al consultar tus citas");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DatosCita datos = leerJson(request, DatosCita.class);
        if (datos == null) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Datos inválidos");
            return;
        }

        try {
            Mascota mascota = mascotaDao.buscarPorId(datos.mascotaId);
            if (mascota == null) {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "Selecciona una de tus mascotas");
                return;
            }
            if (mascota.getUsuarioId() != usuarioId(request)) {
                error(response, HttpServletResponse.SC_FORBIDDEN, "Esa mascota no es tuya");
                return;
            }
            if (servicioDao.obtenerPorId(datos.servicioId) == null) {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "Selecciona un servicio");
                return;
            }

            Cita c = new Cita();
            try {
                c.setFecha(LocalDate.parse(datos.fecha));
                c.setHora(LocalTime.parse(datos.hora));
            } catch (DateTimeParseException | NullPointerException e) {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "La fecha u hora no son válidas");
                return;
            }
            if (c.getFecha().isBefore(LocalDate.now())) {
                error(response, HttpServletResponse.SC_BAD_REQUEST, "La fecha no puede ser anterior a hoy");
                return;
            }

            c.setMascotaId(datos.mascotaId);
            c.setServicioId(datos.servicioId);
            c.setNotas(datos.notas);
            c.setEstado(Cita.PENDIENTE);

            int id = dao.insertar(c);
            responder(response, HttpServletResponse.SC_CREATED, aMapa(dao.buscarPorId(id)));
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo agendar la cita");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DatosCita datos = leerJson(request, DatosCita.class);
        if (datos == null || !Cita.CANCELADA.equals(datos.estado)) {
            error(response, HttpServletResponse.SC_BAD_REQUEST, "Solo puedes cancelar la cita");
            return;
        }

        try {
            Cita c = citaPropia(request, response);
            if (c == null) {
                return;
            }
            if (!Cita.PENDIENTE.equals(c.getEstado()) && !Cita.CONFIRMADA.equals(c.getEstado())) {
                error(response, HttpServletResponse.SC_CONFLICT, "Esta cita ya no se puede cancelar");
                return;
            }
            dao.cambiarEstado(c.getId(), Cita.CANCELADA);
            responder(response, HttpServletResponse.SC_OK, aMapa(dao.buscarPorId(c.getId())));
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo cancelar la cita");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Cita c = citaPropia(request, response);
            if (c == null) {
                return;
            }
            if (!Cita.CANCELADA.equals(c.getEstado())) {
                error(response, HttpServletResponse.SC_CONFLICT, "Primero cancela la cita para poder borrarla");
                return;
            }
            dao.eliminar(c.getId());
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (SQLException e) {
            error(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudo eliminar la cita");
        }
    }

    private Cita citaPropia(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Cita c = dao.buscarPorId(idDeRuta(request));
        if (c == null) {
            error(response, HttpServletResponse.SC_NOT_FOUND, "La cita no existe");
            return null;
        }
        Mascota m = mascotaDao.buscarPorId(c.getMascotaId());
        if (m == null || m.getUsuarioId() != usuarioId(request)) {
            error(response, HttpServletResponse.SC_FORBIDDEN, "Esa cita no es tuya");
            return null;
        }
        return c;
    }

    private Map<String, Object> aMapa(Cita c) {
        Map<String, Object> mapa = new HashMap<>();
        mapa.put("id", c.getId());
        mapa.put("fecha", c.getFecha().toString());
        mapa.put("hora", c.getHora().toString());
        mapa.put("estado", c.getEstado());
        mapa.put("notas", c.getNotas());
        mapa.put("mascota", c.getNombreMascota());
        mapa.put("servicio", c.getNombreServicio());
        return mapa;
    }
}
