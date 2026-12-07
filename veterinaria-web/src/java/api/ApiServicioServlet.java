package api;

import dao.ServicioDAO;
import modelo.Servicio;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/servicios")
public class ApiServicioServlet extends ApiBase {

    private final ServicioDAO dao = new ServicioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<Servicio> servicios = dao.listar();
        String q = request.getParameter("q");

        if (!vacio(q)) {
            String buscar = q.trim().toLowerCase();
            servicios = servicios.stream()
                    .filter(s -> s.getNombre().toLowerCase().contains(buscar))
                    .collect(Collectors.toList());
        }
        responder(response, HttpServletResponse.SC_OK, servicios);
    }
}
