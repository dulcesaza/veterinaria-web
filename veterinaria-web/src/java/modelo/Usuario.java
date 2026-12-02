package modelo;

public class Usuario {

    public static final String ROL_ADMIN = "admin";
    public static final String ROL_CLIENTE = "cliente";

    private int id;
    private String nombre;
    private String correo;
    private String contrasena;
    private String rol;

    public Usuario() {
    }

    public boolean isAdmin() {
        return ROL_ADMIN.equals(rol);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}
