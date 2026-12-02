package conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {

    private static final String ARCHIVO_CONFIG = "/db.properties";
    private static final Properties config = cargarConfiguracion();

    private Conexion() {
    }

    private static Properties cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream entrada = Conexion.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (entrada == null) {
                throw new IllegalStateException(
                        "No se encontró db.properties. Copia db.properties.example y pon tus datos.");
            }
            props.load(entrada);
            Class.forName(props.getProperty("db.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("No se pudo configurar la conexión: " + e.getMessage(), e);
        }
        return props;
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.usuario"),
                config.getProperty("db.contrasena"));
    }
}
