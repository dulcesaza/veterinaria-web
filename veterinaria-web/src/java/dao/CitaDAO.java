package dao;

import conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.Cita;

public class CitaDAO {

    private static final String SELECT_BASE =
            "SELECT c.id, c.fecha, c.hora, c.estado, c.notas, c.mascota_id, c.servicio_id, "
            + "m.nombre AS nombre_mascota, s.nombre AS nombre_servicio, u.nombre AS nombre_dueno "
            + "FROM citas c "
            + "JOIN mascotas m ON m.id = c.mascota_id "
            + "JOIN servicios s ON s.id = c.servicio_id "
            + "JOIN usuarios u ON u.id = m.usuario_id ";

    public int insertar(Cita c) throws SQLException {
        String sql = "INSERT INTO citas (fecha, hora, estado, notas, mascota_id, servicio_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            llenarParametros(ps, c);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                llaves.next();
                return llaves.getInt(1);
            }
        }
    }

    public List<Cita> listar() throws SQLException {
        return consultarLista(SELECT_BASE + "ORDER BY c.fecha, c.hora", null);
    }

    public List<Cita> listarPorUsuario(int usuarioId) throws SQLException {
        return consultarLista(SELECT_BASE + "WHERE m.usuario_id = ? ORDER BY c.fecha, c.hora", usuarioId);
    }

    public Cita buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean actualizar(Cita c) throws SQLException {
        String sql = "UPDATE citas SET fecha = ?, hora = ?, estado = ?, notas = ?, mascota_id = ?, "
                + "servicio_id = ? WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenarParametros(ps, c);
            ps.setInt(7, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE citas SET estado = ? WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM citas WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Cita> consultarLista(String sql, Integer usuarioId) throws SQLException {
        List<Cita> lista = new ArrayList<>();
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (usuarioId != null) {
                ps.setInt(1, usuarioId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private void llenarParametros(PreparedStatement ps, Cita c) throws SQLException {
        ps.setObject(1, c.getFecha());
        ps.setObject(2, c.getHora());
        ps.setString(3, c.getEstado() != null ? c.getEstado() : Cita.PENDIENTE);
        ps.setString(4, c.getNotas());
        ps.setInt(5, c.getMascotaId());
        ps.setInt(6, c.getServicioId());
    }

    private Cita mapear(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setId(rs.getInt("id"));
        c.setFecha(rs.getObject("fecha", LocalDate.class));
        c.setHora(rs.getObject("hora", LocalTime.class));
        c.setEstado(rs.getString("estado"));
        c.setNotas(rs.getString("notas"));
        c.setMascotaId(rs.getInt("mascota_id"));
        c.setServicioId(rs.getInt("servicio_id"));
        c.setNombreMascota(rs.getString("nombre_mascota"));
        c.setNombreServicio(rs.getString("nombre_servicio"));
        c.setNombreDueno(rs.getString("nombre_dueno"));
        return c;
    }
}
