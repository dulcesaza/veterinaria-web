package dao;

import conexion.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import modelo.Mascota;

public class MascotaDAO {

    private static final String SELECT_BASE =
            "SELECT m.id, m.nombre, m.especie, m.raza, m.fecha_nacimiento, m.foto, m.usuario_id, "
            + "u.nombre AS nombre_dueno "
            + "FROM mascotas m JOIN usuarios u ON u.id = m.usuario_id ";

    public int insertar(Mascota m) throws SQLException {
        String sql = "INSERT INTO mascotas (nombre, especie, raza, fecha_nacimiento, foto, usuario_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            llenarParametros(ps, m);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                llaves.next();
                return llaves.getInt(1);
            }
        }
    }

    public List<Mascota> listar() throws SQLException {
        return consultarLista(SELECT_BASE + "ORDER BY m.nombre", null);
    }

    public List<Mascota> listarPorUsuario(int usuarioId) throws SQLException {
        return consultarLista(SELECT_BASE + "WHERE m.usuario_id = ? ORDER BY m.nombre", usuarioId);
    }

    public Mascota buscarPorId(int id) throws SQLException {
        String sql = SELECT_BASE + "WHERE m.id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public boolean actualizar(Mascota m) throws SQLException {
        String sql = "UPDATE mascotas SET nombre = ?, especie = ?, raza = ?, fecha_nacimiento = ?, "
                + "foto = ?, usuario_id = ? WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenarParametros(ps, m);
            ps.setInt(7, m.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE id = ?";
        try (Connection con = Conexion.obtener();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Mascota> consultarLista(String sql, Integer usuarioId) throws SQLException {
        List<Mascota> lista = new ArrayList<>();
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

    private void llenarParametros(PreparedStatement ps, Mascota m) throws SQLException {
        ps.setString(1, m.getNombre());
        ps.setString(2, m.getEspecie());
        ps.setString(3, m.getRaza());
        ps.setObject(4, m.getFechaNacimiento());
        ps.setString(5, m.getFoto());
        ps.setInt(6, m.getUsuarioId());
    }

    private Mascota mapear(ResultSet rs) throws SQLException {
        Mascota m = new Mascota();
        m.setId(rs.getInt("id"));
        m.setNombre(rs.getString("nombre"));
        m.setEspecie(rs.getString("especie"));
        m.setRaza(rs.getString("raza"));
        m.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
        m.setFoto(rs.getString("foto"));
        m.setUsuarioId(rs.getInt("usuario_id"));
        m.setNombreDueno(rs.getString("nombre_dueno"));
        return m;
    }
}
