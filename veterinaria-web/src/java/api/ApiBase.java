package api;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.Map;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public abstract class ApiBase extends HttpServlet {

    protected final Gson gson = new Gson();

    protected void responder(HttpServletResponse response, int estado, Object datos) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(gson.toJson(datos));
    }

    protected void error(HttpServletResponse response, int estado, String mensaje) throws IOException {
        responder(response, estado, Map.of("error", mensaje));
    }

    protected <T> T leerJson(HttpServletRequest request, Class<T> tipo) throws IOException {
        try {
            return gson.fromJson(request.getReader(), tipo);
        } catch (JsonSyntaxException e) {
            return null;
        }
    }

    protected int usuarioId(HttpServletRequest request) {
        return (int) request.getAttribute("usuarioId");
    }

    protected int idDeRuta(HttpServletRequest request) {
        String ruta = request.getPathInfo();
        if (ruta == null || ruta.length() < 2) {
            return 0;
        }
        try {
            return Integer.parseInt(ruta.substring(1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    protected boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
