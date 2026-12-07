package controlador;

import dao.ServicioDAO;
import modelo.Servicio;
import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/servicios")
public class ServicioServlet extends HttpServlet {

    private final ServicioDAO dao = new ServicioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");

        if ("editar".equals(accion)) {
            int id = leerId(request);
            Servicio servicio = id > 0 ? dao.obtenerPorId(id) : null;
            if (servicio == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("servicioEditar", servicio);
        }

        request.setAttribute("servicios", dao.listar());
        request.getRequestDispatcher("/WEB-INF/vistas/servicios.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");

        if ("eliminar".equals(accion)) {
            int id = leerId(request);
            if (id > 0 && dao.eliminar(id)) {
                request.getSession().setAttribute("mensaje", "Servicio eliminado");
            } else {
                request.getSession().setAttribute("error", "No se pudo eliminar el servicio");
            }
            response.sendRedirect("servicios");
            return;
        }

        String nombre = request.getParameter("nombre");
        String precioStr = request.getParameter("precio");
        int id = leerId(request);

        double precio;
        try {
            precio = Double.parseDouble(precioStr);
        } catch (NumberFormatException | NullPointerException e) {
            precio = -1;
        }

        if (nombre == null || nombre.isBlank() || precio < 0) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", "Escribe un nombre y un precio válido");
            request.setAttribute("servicios", dao.listar());
            request.getRequestDispatcher("/WEB-INF/vistas/servicios.jsp").forward(request, response);
            return;
        }

        Servicio s = new Servicio();
        s.setNombre(nombre.trim());
        s.setPrecio(precio);
        s.setFoto("sin_foto.jpg");

        boolean ok;
        if (id > 0) {
            s.setId(id);
            ok = dao.actualizar(s);
        } else {
            ok = dao.insertar(s);
        }

        if (ok) {
            request.getSession().setAttribute("mensaje", id > 0 ? "Servicio actualizado" : "Servicio agregado");
        } else {
            request.getSession().setAttribute("error", "No se pudo guardar el servicio");
        }
        response.sendRedirect("servicios");
    }

    private int leerId(HttpServletRequest request) {
        try {
            return Integer.parseInt(request.getParameter("id"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
