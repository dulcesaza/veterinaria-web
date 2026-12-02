package conexion;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {
    
    public Connection conectar() {
        Connection con = null;
        
        try {
            String url = "jdbc:mysql://localhost:3306/veterinaria_db?useSSL=false&serverTimezone=UTC";
            String user = "root"; 
            String pass = "";

            con = DriverManager.getConnection(url, user, pass);
            System.out.println("¡Conectado exitosamente a la base de datos!");
            
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
        
        return con;
    }
    public static void main(String[] args) {
        Conexion prueba = new Conexion();
        prueba.conectar();
    }
}