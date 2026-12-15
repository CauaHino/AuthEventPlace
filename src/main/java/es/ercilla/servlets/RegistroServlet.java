package es.ercilla.servlets;

import java.io.IOException;
import es.ercilla.autenticacion.config.InicioAplicacion;
import es.ercilla.autenticacion.seguridad.Cookies;
import es.ercilla.autenticacion.seguridad.JwtService;
import es.ercilla.persistencia.dao.UsuarioDAO;
import es.ercilla.persistencia.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/vistas/registro.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email");
        String nombreUsuario = req.getParameter("usuario");
        String password = req.getParameter("password");
        String repetir = req.getParameter("repetirPassword");
        String rolParam = req.getParameter("rol");

        // 1. Validación de campos
        if (email == null || email.isBlank() || email.length() > 120 || !email.contains("@") ||
                nombreUsuario == null || nombreUsuario.isBlank() || nombreUsuario.length() > 80 ||
                password == null || password.length() < 6 || !password.equals(repetir)) {

            req.setAttribute("error", "Revisa los datos: correo válido, nombre de usuario y contraseña de al menos 6 caracteres que coincidan.");
            req.getRequestDispatcher("/WEB-INF/vistas/registro.jsp").forward(req, resp);
            return;
        }

        // 2. Sanitizar rol (solo permitir CLIENTE o PROPIETARIO desde el formulario)
        String rolSeguro = "PROPIETARIO".equalsIgnoreCase(rolParam) ? "PROPIETARIO" : "CLIENTE";

        // 3. Registrar en Oracle usando tu nuevo UsuarioDAO
        UsuarioDAO dao = new UsuarioDAO();
        Usuario creado = dao.registrar(email.trim(), nombreUsuario.trim(), password, rolSeguro);

        if (creado == null) {
            resp.setStatus(HttpServletResponse.SC_CONFLICT);
            req.setAttribute("error", "Ya existe una cuenta registrada con ese correo electrónico.");
            req.getRequestDispatcher("/WEB-INF/vistas/registro.jsp").forward(req, resp);
            return;
        }

        // 4. Auto-login tras registrarse: genera JWT (email como subject, usuario como nombre)
        JwtService jwt = (JwtService) getServletContext().getAttribute(InicioAplicacion.JWT);
        String token = jwt.generar(creado.getEmail(), creado.getUsuario(), creado.getRol(), jwt.nuevoCsrf());
        Cookies.guardar(req, resp, token);

        // 5. Redirigir a Avalonia (si venía redirect_uri) o al panel web
        String redirectUri = (String) req.getSession().getAttribute("redirect_uri");
        if (redirectUri != null) {
            req.getSession().removeAttribute("redirect_uri");
            resp.sendRedirect(redirectUri + "?token=" + token);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/panel");
    }
}