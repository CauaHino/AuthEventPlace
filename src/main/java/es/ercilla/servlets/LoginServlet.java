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
import org.mindrot.jbcrypt.BCrypt;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest req,
						 HttpServletResponse resp)
			throws ServletException, IOException {

		// Guardar redirect_uri en sesión si viene desde Avalonia
		String redirectUri = req.getParameter("redirect_uri");
		if (redirectUri != null && !redirectUri.isBlank()) {
			req.getSession().setAttribute("redirect_uri", redirectUri);
		}

		req.setAttribute("googleClientId",
				System.getenv("GOOGLE_CLIENT_ID"));

		req.getRequestDispatcher("/WEB-INF/vistas/login.jsp")
				.forward(req, resp);
	}

	@Override
	protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
		req.setCharacterEncoding("UTF-8");
		String email = req.getParameter("email");
		String password = req.getParameter("password");

		if (email == null || password == null || email.length() > 120 || password.length() > 1024) {
			error(req, resp);
			return;
		}

		UsuarioDAO usuarioDAO = new UsuarioDAO();
		Usuario usuario = usuarioDAO.buscar(email.trim());

		if (usuario == null ||
				usuario.getGoogleId() != null ||
				!BCrypt.checkpw(password, usuario.getPassword())) {

			error(req, resp);
			return;
		}

		JwtService jwt = (JwtService) getServletContext().getAttribute(InicioAplicacion.JWT);
		String token = jwt.generar(
				usuario.getEmail(),
				usuario.getUsuario(),
				usuario.getRol(),
				jwt.nuevoCsrf());

		Cookies.guardar(req, resp, token);

		// Si viene de Avalonia (Web o Android), devolver el token en la URL de retorno
		String redirectUri = (String) req.getSession().getAttribute("redirect_uri");
		if (redirectUri != null && !redirectUri.isBlank()) {
			req.getSession().removeAttribute("redirect_uri");
			resp.sendRedirect(redirectUri + "?token=" + token);
			return;
		}

		resp.sendRedirect(req.getContextPath() + "/panel");
	}

	private void error(HttpServletRequest req, HttpServletResponse resp)
			throws ServletException, IOException {

		resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

		req.setAttribute("error", "Correo o contraseña incorrectos");

		req.setAttribute("googleClientId",
				System.getenv("GOOGLE_CLIENT_ID"));

		req.getRequestDispatcher("/WEB-INF/vistas/login.jsp")
				.forward(req, resp);
	}
}