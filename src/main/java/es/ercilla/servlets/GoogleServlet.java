package es.ercilla.servlets;

import es.ercilla.autenticacion.config.InicioAplicacion;
import es.ercilla.autenticacion.seguridad.Cookies;
import es.ercilla.autenticacion.seguridad.JwtService;
import es.ercilla.persistencia.dao.UsuarioDAO;
import es.ercilla.persistencia.modelo.Usuario;
import es.ercilla.util.GoogleService;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/google")
public class GoogleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final GoogleService googleService = new GoogleService();

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp) throws IOException {

        // Protección CSRF de Google
        String csrf = req.getParameter("g_csrf_token");
        String csrfCookie = null;

        if (req.getCookies() != null) {
            for (Cookie cookie : req.getCookies()) {
                if (cookie.getName().equals("g_csrf_token")) {
                    csrfCookie = cookie.getValue();
                }
            }
        }

        if (csrf == null || csrf.isBlank() || !csrf.equals(csrfCookie)) {
            resp.sendError(403);
            return;
        }

        // Verificar identidad de Google
        GoogleIdToken.Payload datos;
        try {
            String credential = req.getParameter("credential");
            datos = googleService.verificar(credential);
        } catch (Exception e) {
            resp.sendError(401, "Token de Google no válido");
            return;
        }

        String googleId = datos.getSubject();
        String email = datos.getEmail();
        String nombreGoogle = (String) datos.get("name");

        if (!Boolean.TRUE.equals(datos.getEmailVerified())
                || googleId == null || googleId.isBlank()
                || email == null || email.isBlank()
                || email.length() > 120) {

            resp.sendError(401, "Identidad no válida");
            return;
        }

        try {
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            Usuario usuario = usuarioDAO.buscarOCrearGoogle(googleId, email, nombreGoogle);

            if (usuario == null) {
                resp.sendError(409, "Ya existe una cuenta registrada con ese correo");
                return;
            }

            if ("PENDIENTE".equalsIgnoreCase(usuario.getRol())) {
                req.getSession().setAttribute("email_pendiente", usuario.getEmail());
                req.getSession().setAttribute("nombre_sugerido", usuario.getUsuario());
                resp.sendRedirect(req.getContextPath() + "/completar-perfil");
                return;
            }

            JwtService jwt = (JwtService) getServletContext().getAttribute(InicioAplicacion.JWT);

            String token = jwt.generar(
                    usuario.getEmail(),
                    usuario.getUsuario(),
                    usuario.getRol(),
                    jwt.nuevoCsrf());

            jwt.validar(token);
            Cookies.guardar(req, resp, token);

            // Si viene de Avalonia (Web o Android), devolver el token en la URL de retorno
            String redirectUri = (String) req.getSession().getAttribute("redirect_uri");
            if (redirectUri != null && !redirectUri.isBlank()) {
                req.getSession().removeAttribute("redirect_uri");
                resp.sendRedirect(redirectUri + "?token=" + token);
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/panel");

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendError(500, "Error al registrar o autenticar al usuario");
        }
    }
}