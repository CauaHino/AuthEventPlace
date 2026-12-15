<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Crear cuenta — EventPlace</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="layout-centered">
  <main class="card">
    <h1>Crear cuenta</h1>
    <p class="subtitle">Regístrate para empezar a reservar o publicar espacios</p>

    <c:if test="${not empty error}">
      <div class="alert-error" role="alert"><c:out value="${error}" /></div>
    </c:if>

    <form class="form-stack" action="${pageContext.request.contextPath}/registro" method="post" id="registroForm">
      <div class="form-group">
        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" maxlength="120" autocomplete="email"
               placeholder="nombre@empresa.es" required autofocus>
      </div>

      <div class="form-group">
        <label for="usuario">Nombre de usuario</label>
        <input type="text" id="usuario" name="usuario" maxlength="80" autocomplete="off"
               placeholder="Cómo quieres que te vean" required>
      </div>

      <div class="form-group">
        <label for="rol">Tipo de perfil</label>
        <select id="rol" name="rol" required
                style="padding: 10px 12px; border-radius: 8px; border: 1px solid #26FFFFFF; background: #12141A; color: #F8FAFC; font-size: 14px;">
          <option value="CLIENTE">Organizador (Busco y reservo espacios)</option>
          <option value="PROPIETARIO">Propietario (Publico y gestiono mis espacios)</option>
        </select>
      </div>

      <div class="form-group">
        <label for="password">Contraseña</label>
        <input type="password" id="password" name="password" minlength="6" autocomplete="new-password" required>
      </div>

      <div class="form-group">
        <label for="repetirPassword">Repetir contraseña</label>
        <input type="password" id="repetirPassword" name="repetirPassword" minlength="6" autocomplete="new-password" required>
      </div>

      <button type="submit" class="btn btn-primary" id="submitBtn">Registrarme y entrar</button>
    </form>

    <p class="subtitle" style="margin-top: 18px; margin-bottom: 0; text-align: center;">
      ¿Ya tienes cuenta?
      <a href="${pageContext.request.contextPath}/login" style="color: #22D3EE; font-weight: 600; text-decoration: none;">
        Inicia sesión
      </a>
    </p>
  </main>

  <script>
    document.getElementById('registroForm').addEventListener('submit', function () {
      const btn = document.getElementById('submitBtn');
      btn.disabled = true;
      btn.textContent = 'Creando cuenta...';
    });
  </script>
</body>
</html>