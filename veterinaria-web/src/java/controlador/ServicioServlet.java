package controlador;

import dao.ServicioDAO;
import modelo.Servicio;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/servicios")
public class ServicioServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");
        ServicioDAO dao = new ServicioDAO();

        // Lógica para ELIMINAR
        if ("eliminar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            dao.eliminar(id);
            response.sendRedirect("servicios");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        List<Servicio> lista = dao.listar();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Admin - Servicios</title>");
        out.println("<link rel='stylesheet' href='../css/estilos.css'>"); 
        out.println("</head>");
        out.println("<body>");
        
        out.println("<h1>Administración de Servicios</h1>");
        
        // Lógica de la vista (Insertar o Editar)
        if ("editar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Servicio servicioEditar = dao.obtenerPorId(id);
            if (servicioEditar != null) {
                out.println("<h3>Editar Servicio</h3>");
                out.println("<form action='servicios' method='POST'>");
                out.println("<input type='hidden' name='id' value='" + servicioEditar.getId() + "'>");
                out.println("<label>Nombre:</label>");
                out.println("<input type='text' name='nombre' value='" + servicioEditar.getNombre() + "' required> ");
                out.println("<label>Precio:</label>");
                out.println("<input type='number' step='0.01' name='precio' value='" + servicioEditar.getPrecio() + "' required> ");
                out.println("<button type='submit'>Actualizar Servicio</button>");
                out.println("</form>");
            }
        } else {
            out.println("<h3>Agregar Nuevo Servicio</h3>");
            out.println("<form action='servicios' method='POST'>");
            out.println("<label>Nombre:</label>");
            out.println("<input type='text' name='nombre' required> ");
            out.println("<label>Precio:</label>");
            out.println("<input type='number' step='0.01' name='precio' required> ");
            out.println("<button type='submit'>Guardar Servicio</button>");
            out.println("</form>");
        }
        
        out.println("<h3>Lista de Servicios</h3>");
        out.println("<table>");
        out.println("<thead>");
        out.println("<tr><th>ID</th><th>Nombre</th><th>Precio</th><th>Acciones</th></tr>");
        out.println("</thead>");
        out.println("<tbody>");
        
        if (lista != null && !lista.isEmpty()) {
            for (Servicio s : lista) {
                out.println("<tr>");
                out.println("<td>" + s.getId() + "</td>");
                out.println("<td>" + s.getNombre() + "</td>");
                out.println("<td>$" + s.getPrecio() + "</td>");
                out.println("<td>");
                out.println("<a href='servicios?accion=editar&id=" + s.getId() + "'>Editar</a> | ");
                out.println("<a href='servicios?accion=eliminar&id=" + s.getId() + "' onclick='return confirm(\"¿Seguro que deseas eliminar?\")'>Eliminar</a>");
                out.println("</td>");
                out.println("</tr>");
            }
        } else {
            out.println("<tr><td colspan='4'>No hay servicios registrados.</td></tr>");
        }
        
        out.println("</tbody>");
        out.println("</table>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String nombre = request.getParameter("nombre");
        String precioStr = request.getParameter("precio");
        String idStr = request.getParameter("id");
        
        try {
            double precio = Double.parseDouble(precioStr);
            Servicio s = new Servicio();
            s.setNombre(nombre);
            s.setPrecio(precio);
            s.setFoto("sin_foto.jpg");
            
            ServicioDAO dao = new ServicioDAO();
            
            if (idStr != null && !idStr.isEmpty()) {
                s.setId(Integer.parseInt(idStr));
                dao.actualizar(s);
            } else {

                dao.insertar(s);
            }
        } catch (Exception e) {
            System.out.println("Error al procesar formulario: " + e.getMessage());
        }
        
        response.sendRedirect("servicios");
    }
}