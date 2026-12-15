<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <script src="https://accounts.google.com/gsi/client" async defer></script>
  <title>Identificación — EventPlace</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="layout-centered">
  <main class="card">
    <h1>Acceso a la aplicación</h1>
    <p class="subtitle">Introduce tus credenciales para continuar</p>

    <c:if test="${not empty error}">
      <div class="alert-error" role="alert">
        <c:out value="${error}" />
      </div>
    </c:if>

    <form class="form-stack" action="${pageContext.request.contextPath}/login" method="post" id="loginForm">
      <div class="form-group">
        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" maxlength="120" autocomplete="email" placeholder="nombre@empresa.es" required autofocus>
      </div>

      <div class="form-group">
        <label for="password">Contraseña</label>
        <input type="password" id="password" name="password" autocomplete="current-password" required>
      </div>

      <button type="submit" class="btn btn-primary" id="submitBtn">Entrar</button>
    </form>

    <div class="auth-divider">
      <span>o continúa con</span>
    </div>

    <div class="social-login">
      <div id="g_id_onload"
           data-client_id="${googleClientId}"
           data-login_uri="http://localhost:8081${pageContext.request.contextPath}/google"
           data-ux_mode="redirect"
           data-auto_prompt="false">
      </div>

      <div class="g_id_signin"
           data-type="standard"
           data-size="large"
           data-theme="outline"
           data-text="continue_with"
           data-shape="rectangular">
      </div>
    </div>

    <p class="subtitle" style="margin-top: 22px; margin-bottom: 0; text-align: center;">
      ¿Aún no tienes cuenta?
      <a href="${pageContext.request.contextPath}/registro" style="color: #22D3EE; font-weight: 600; text-decoration: none;">
        Regístrate aquí
      </a>
    </p>
  </main>

  <script>
    document.getElementById('loginForm').addEventListener('submit', function () {
      const btn = document.getElementById('submitBtn');
      btn.disabled = true;
      btn.textContent = 'Accediendo...';
    });
  </script>
</body>
</html>