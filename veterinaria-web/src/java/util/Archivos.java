package util;

import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class Archivos {

    public static final File CARPETA = new File(System.getProperty("user.home"), "veterinaria-uploads");
    public static final long MAXIMO = 2 * 1024 * 1024;

    public static boolean hayArchivo(Part parte) {
        return parte != null && parte.getSize() > 0;
    }

    public static boolean esImagenValida(Part parte) {
        String tipo = parte.getContentType();
        boolean tipoOk = "image/jpeg".equals(tipo) || "image/png".equals(tipo) || "image/webp".equals(tipo);
        return tipoOk && parte.getSize() <= MAXIMO;
    }

    public static String guardar(Part parte) throws IOException {
        if (!CARPETA.exists()) {
            CARPETA.mkdirs();
        }
        String tipo = parte.getContentType();
        String extension = tipo.equals("image/png") ? ".png" : tipo.equals("image/webp") ? ".webp" : ".jpg";
        String nombre = UUID.randomUUID() + extension;
        parte.write(new File(CARPETA, nombre).getAbsolutePath());
        return nombre;
    }

    public static File buscar(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.contains("..") || nombre.contains("/") || nombre.contains("\\")) {
            return null;
        }
        File archivo = new File(CARPETA, nombre);
        return archivo.isFile() ? archivo : null;
    }

    public static void borrar(String nombre) {
        File archivo = buscar(nombre);
        if (archivo != null) {
            archivo.delete();
        }
    }
}
