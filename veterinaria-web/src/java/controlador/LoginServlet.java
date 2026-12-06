package controlador;

import dao.UsuarioDAO;
import modelo.Usuario;
import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Login - Veterinaria</title>");
        out.println("<link rel='stylesheet' href='css/estilos.css'>");
        out.println("</head>");
        out.println("<body style='display:flex; justify-content:center; align-items:center; height:100vh;'>");
        out.println("<div style='background:white; padding:30px; border-radius:8px; box-shadow:0 4px 6px rgba(0,0,0,0.1);'>");
        out.println("<h1>Iniciar Sesión</h1>");
        out.println("<form action='login' method='POST'>");
        out.println("<label>Correo:</label><br>");
        out.println("<input type='email' name='correo' required><br><br>");
        out.println("<label>Contraseña:</label><br>");
        out.println("<input type='password' name='contrasena' required><br><br>");
        out.println("<button type='submit'>Entrar</button>");
        out.println("</form>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String correo = request.getParameter("correo");
        String contrasena = request.getParameter("contrasena");
        
        try {
            UsuarioDAO dao = new UsuarioDAO();
            Usuario user = dao.autenticar(correo, contrasena);
            
            if (user != null) {
                HttpSession session = request.getSession();
                session.setAttribute("usuarioLogueado", user);
                response.sendRedirect("admin/servicios");
            } else {
                response.sendRedirect("login?error=1");
            }
        } catch (Exception e) {
            System.out.println("Error en login: " + e.getMessage());
            response.sendRedirect("login?error=2");
        }
    }
}