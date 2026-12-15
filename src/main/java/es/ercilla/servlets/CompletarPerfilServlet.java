package es.ercilla.servlets;

import java.io.IOException;
import es.ercilla.autenticacion.config.InicioAplicacion;
import es.ercilla.autenticacion.seguridad.Cookies;
import es.ercilla.autenticacion.seguridad.JwtService;
import es.ercilla.persistencia.dao.UsuarioDAO;
import es.ercilla.persistencia.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/completar-perfil")
public class CompletarPerfilServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String emailPendiente = (String) req.getSession().getAttribute("email_pendiente");
        if (emailPendiente == null || emailPendiente.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        req.getRequestDispatcher("/WEB-INF/vistas/completar-perfil.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String emailPendiente = (String) req.getSession().getAttribute("email_pendiente");
        if (emailPendiente == null || emailPendiente.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String nombreUsuario = req.getParameter("usuario");
        String rolParam = req.getParameter("rol");

        if (nombreUsuario == null || nombreUsuario.isBlank() || nombreUsuario.length() > 80) {
            req.setAttribute("error", "Introduce un nombre de usuario válido (máximo 80 caracteres).");
            req.getRequestDispatcher("/WEB-INF/vistas/completar-perfil.jsp").forward(req, resp);
            return;
        }

        String rolSeguro = "PROPIETARIO".equalsIgnoreCase(rolParam) ? "PROPIETARIO" : "CLIENTE";

        UsuarioDAO dao = new UsuarioDAO();
        Usuario actualizado = dao.actualizarPerfil(emailPendiente, nombreUsuario, rolSeguro);

        if (actualizado == null) {
            resp.sendError(500, "Error al guardar el perfil en la base de datos");
            return;
        }

        req.getSession().removeAttribute("email_pendiente");
        req.getSession().removeAttribute("nombre_sugerido");

        // Generar el JWT definitivo con el nombre y rol elegidos
        JwtService jwt = (JwtService) getServletContext().getAttribute(InicioAplicacion.JWT);
        String token = jwt.generar(actualizado.getEmail(), actualizado.getUsuario(), actualizado.getRol(), jwt.nuevoCsrf());
        Cookies.guardar(req, resp, token);

        // Recuperar redirect_uri (de sesión o de la cookie REDIRECT_URI) y volver a Avalonia
        String redirectUri = obtenerYLimpiarRedirectUri(req, resp);
        if (redirectUri != null && !redirectUri.isBlank()) {
            resp.sendRedirect(redirectUri + "?token=" + token);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/panel");
    }

    private String obtenerYLimpiarRedirectUri(HttpServletRequest req, HttpServletResponse resp) {
        String redirectUri = (String) req.getSession().getAttribute("redirect_uri");
        req.getSession().removeAttribute("redirect_uri");

        if ((redirectUri == null || redirectUri.isBlank()) && req.getCookies() != null) {
            for (Cookie c : req.getCookies()) {
                if ("REDIRECT_URI".equals(c.getName()) && !c.getValue().isBlank()) {
                    redirectUri = java.net.URLDecoder.decode(c.getValue(), java.nio.charset.StandardCharsets.UTF_8);
                }
            }
        }

        Cookie borrar = new Cookie("REDIRECT_URI", "");
        borrar.setPath("/");
        borrar.setMaxAge(0);
        resp.addCookie(borrar);

        return redirectUri;
    }
}