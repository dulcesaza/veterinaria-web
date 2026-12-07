package controlador;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import util.Archivos;

@WebServlet("/imagenes/*")
public class ImagenServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String ruta = request.getPathInfo();
        File archivo = ruta == null ? null : Archivos.buscar(ruta.substring(1));

        if (archivo == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(getServletContext().getMimeType(archivo.getName()));
        response.setContentLengthLong(archivo.length());
        Files.copy(archivo.toPath(), response.getOutputStream());
    }
}
