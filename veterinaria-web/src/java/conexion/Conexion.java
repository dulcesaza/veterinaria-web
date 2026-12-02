package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {
    public static Connection obtener() throws SQLException {
        try {
            String url = "jdbc:mysql://localhost:3306/veterinaria_db?useSSL=false&serverTimezone=UTC";
            String user = "root"; 
            String pass = ""; 
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(url, user, pass);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver no encontrado", e);
        }
    }
    public Connection conectar() {
        try {
            return obtener();
        } catch (SQLException e) {
            System.out.println("❌ Error de conexión: " + e.getMessage());
            return null;
        }
    }
}