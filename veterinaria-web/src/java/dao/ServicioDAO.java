package dao;

import conexion.Conexion;
import modelo.Servicio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {
    public boolean insertar(Servicio s) {
        String sql = "INSERT INTO servicios (nombre, precio, foto) VALUES (?, ?, ?)";
        try (Connection con = new Conexion().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getNombre());
            ps.setDouble(2, s.getPrecio());
            ps.setString(3, s.getFoto());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error al insertar: " + e.getMessage());
            return false;
        }
    }
    public List<Servicio> listar() {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT * FROM servicios";
        try (Connection con = new Conexion().conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Servicio s = new Servicio();
                s.setId(rs.getInt("id"));
                s.setNombre(rs.getString("nombre"));
                s.setPrecio(rs.getDouble("precio"));
                s.setFoto(rs.getString("foto"));
                lista.add(s);
            }
        } catch (Exception e) {
            System.out.println("Error al listar: " + e.getMessage());
        }
        return lista;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM servicios WHERE id = ?";
        try (Connection con = new Conexion().conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Error al eliminar: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        ServicioDAO dao = new ServicioDAO();
        System.out.println("--- LISTA DE SERVICIOS ---");
        List<Servicio> lista = dao.listar();
        for (Servicio s : lista) {
            System.out.println(s.getId() + " | " + s.getNombre() + " | $" + s.getPrecio());
        }
    }
}
