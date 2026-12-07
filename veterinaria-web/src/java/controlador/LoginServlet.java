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
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Login - Veterinaria</title>");
        out.println("<link rel='stylesheet' href='css/estilos.css'>");
        out.println("</head>");
        
        out.println("<body class='pagina-login'>");
   
        out.println("<div class='caja-login'>");
        out.println("<h1 style='font-size: 24px; padding: 15px;'>Iniciar Sesión</h1>");
        
        out.println("<form action='login' method='POST' class='form-login'>");
        
        out.println("<label>Correo:</label>");
        out.println("<input type='email' name='correo' required>");
        
        out.println("<label>Contraseña:</label>");
        out.println("<input type='password' name='contrasena' required>");
        
        out.println("<button type='submit' style='margin-top: 15px;'>Entrar</button>");
        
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
                if (user.isAdmin()) {
                    response.sendRedirect("admin/servicios");
                } else {
                    response.sendRedirect("index.html");
                }
            } else {
                response.sendRedirect("login?error=1");
            }
        } catch (Exception e) {
            System.out.println("Error en login: " + e.getMessage());
            response.sendRedirect("login?error=2");
        }
    }
}