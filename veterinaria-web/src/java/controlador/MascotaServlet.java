package controlador;

import dao.MascotaDAO;
import dao.UsuarioDAO;
import modelo.Mascota;
import modelo.Usuario;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin/mascotas")
public class MascotaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");
        MascotaDAO dao = new MascotaDAO();
        UsuarioDAO userDao = new UsuarioDAO();

        if ("eliminar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                dao.eliminar(id);
            } catch (Exception e) { System.out.println("Error al eliminar: " + e.getMessage()); }
            response.sendRedirect("mascotas");
            return;
        }

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html><head><meta charset='UTF-8'><title>Admin - Mascotas</title>");
        out.println("<link rel='stylesheet' href='../css/estilos.css'></head><body>");
        out.println("<h1>Gestión de Mascotas</h1>");

        if ("editar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                Mascota m = dao.buscarPorId(id);
                if (m != null) {
                    out.println("<h3>Editar Mascota</h3>");
                    out.println("<form action='mascotas' method='POST'>");
                    out.println("<input type='hidden' name='id' value='" + m.getId() + "'>");
                    out.println("Nombre: <input type='text' name='nombre' value='" + m.getNombre() + "' required> ");
                    out.println("Especie: <input type='text' name='especie' value='" + m.getEspecie() + "' required> ");
                    out.println("Raza: <input type='text' name='raza' value='" + (m.getRaza()!=null?m.getRaza():"") + "'> ");
                    out.println("Fecha Nac: <input type='date' name='fecha' value='" + m.getFechaNacimiento() + "' required> ");
                    out.println("<button type='submit'>Actualizar Mascota</button>");
                    out.println("</form>");
                }
            } catch (Exception e) { System.out.println("Error al editar: " + e.getMessage()); }
        } else {
            out.println("<h3>Agregar Nueva Mascota</h3>");
            out.println("<form action='mascotas' method='POST'>");
            out.println("Nombre: <input type='text' name='nombre' required> ");
            out.println("Especie: <input type='text' name='especie' required> ");
            out.println("Raza: <input type='text' name='raza'> ");
            out.println("Fecha Nac: <input type='date' name='fecha' required> ");
            out.println("Dueño: <select name='usuario_id' required>");
            try {
                List<Usuario> usuarios = userDao.listar();
                for (Usuario u : usuarios) {
                    out.println("<option value='" + u.getId() + "'>" + u.getNombre() + "</option>");
                }
            } catch (Exception e) { System.out.println("Error cargando usuarios: " + e.getMessage()); }
            out.println("</select> ");
            out.println("<button type='submit'>Guardar Mascota</button>");
            out.println("</form>");
        }

        out.println("<h3>Lista de Mascotas</h3>");
        out.println("<table><thead><tr><th>ID</th><th>Nombre</th><th>Especie</th><th>Dueño</th><th>Acciones</th></tr></thead><tbody>");
        try {
            List<Mascota> lista = dao.listar();
            for (Mascota m : lista) {
                out.println("<tr>");
                out.println("<td>" + m.getId() + "</td>");
                out.println("<td>" + m.getNombre() + "</td>");
                out.println("<td>" + m.getEspecie() + " (" + m.getRaza() + ")</td>");
                out.println("<td>" + m.getNombreDueno() + "</td>");
                out.println("<td>");
                out.println("<a href='mascotas?accion=editar&id=" + m.getId() + "'>Editar</a> | ");
                
                out.println("<a href='javascript:void(0);' onclick=\"imprimirFicha('" + m.getNombre() + "', '" + m.getEspecie() + "', '" + m.getRaza() + "', '" + m.getFechaNacimiento() + "', '" + m.getNombreDueno() + "')\">Imprimir</a> | ");
                
                out.println("<form action='mascotas' method='POST' style='display:inline;'>");
                out.println("<input type='hidden' name='accion' value='eliminar'>");
                out.println("<input type='hidden' name='id' value='" + m.getId() + "'>");
                out.println("<button type='submit' class='btn-link' onclick='return confirm(\"¿Seguro que deseas eliminar?\")'>Eliminar</button>");
                out.println("</form>");
                
                out.println("</td></tr>");
            }
        } catch (Exception e) {
            out.println("<tr><td colspan='5'>Error al cargar la lista: " + e.getMessage() + "</td></tr>");
        }
        out.println("</tbody></table>");
        out.println("<br><a href='servicios' class='btn'>Ir a Servicios</a>");

        out.println("<script>");
        out.println("function imprimirFicha(nombre, especie, raza, fecha, dueno) {");
        out.println("  var ventana = window.open('', '_blank');");
        out.println("  ventana.document.write('<html><head><title>Ficha de Mascota</title>');");
        out.println("  ventana.document.write('<style>body{font-family: Arial; padding: 40px; text-align: center;} h1{color: #2c3e50;} table{margin: 0 auto; width: 50%; border-collapse: collapse;} th, td{border: 1px solid #ddd; padding: 12px; text-align: left;} th{background-color: #f2f2f2;}</style>');");
        out.println("  ventana.document.write('</head><body>');");
        out.println("  ventana.document.write('<h1>Veterinaria Huellitas</h1>');");
        out.println("  ventana.document.write('<h2>Ficha Clínica de Mascota</h2>');");
        out.println("  ventana.document.write('<table>');");
        out.println("  ventana.document.write('<tr><th>Nombre:</th><td>' + nombre + '</td></tr>');");
        out.println("  ventana.document.write('<tr><th>Especie:</th><td>' + especie + '</td></tr>');");
        out.println("  ventana.document.write('<tr><th>Raza:</th><td>' + raza + '</td></tr>');");
        out.println("  ventana.document.write('<tr><th>Fecha Nacimiento:</th><td>' + fecha + '</td></tr>');");
        out.println("  ventana.document.write('<tr><th>Dueño:</th><td>' + dueno + '</td></tr>');");
        out.println("  ventana.document.write('</table>');");
        out.println("  ventana.document.write('<br><br><button onclick=\"window.print()\" style=\"padding:10px 20px; font-size:16px;\">Imprimir / Guardar PDF</button>');");
        out.println("  ventana.document.write('</body></html>');");
        out.println("  ventana.document.close();");
        out.println("}");
        out.println("</script>");

        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String accion = request.getParameter("accion");
        
        if ("eliminar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                MascotaDAO dao = new MascotaDAO();
                dao.eliminar(id);
            } catch (Exception e) {
                System.out.println("Error al eliminar: " + e.getMessage());
            }
            response.sendRedirect("mascotas");
            return;
        }

        try {
            String nombre = request.getParameter("nombre");
            String especie = request.getParameter("especie");
            String raza = request.getParameter("raza");
            String fechaStr = request.getParameter("fecha");
            String usuarioIdStr = request.getParameter("usuario_id");
            String idStr = request.getParameter("id");

            Mascota m = new Mascota();
            m.setNombre(nombre);
            m.setEspecie(especie);
            m.setRaza(raza);
            m.setFechaNacimiento(LocalDate.parse(fechaStr));
            m.setFoto("sin_foto.jpg");
            
            if(usuarioIdStr != null && !usuarioIdStr.isEmpty()) {
                 m.setUsuarioId(Integer.parseInt(usuarioIdStr));
            } else {
                 m.setUsuarioId(1); 
            }

            MascotaDAO dao = new MascotaDAO();
            if (idStr != null && !idStr.isEmpty()) {
                m.setId(Integer.parseInt(idStr));
                dao.actualizar(m);
            } else {
                dao.insertar(m);
            }
        } catch (Exception e) {
            System.out.println("Error al guardar mascota: " + e.getMessage());
        }
        response.sendRedirect("mascotas");
    }
}