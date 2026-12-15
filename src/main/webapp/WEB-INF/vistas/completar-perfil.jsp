<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Completa tu perfil — EventPlace</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="layout-centered">
  <main class="card">
    <h1>¡Ya casi estás!</h1>
    <p class="subtitle">Elige cómo quieres aparecer y operar en EventPlace</p>

    <c:if test="${not empty error}">
      <div class="alert-error" role="alert"><c:out value="${error}" /></div>
    </c:if>

    <form class="form-stack" action="${pageContext.request.contextPath}/completar-perfil" method="post" autocomplete="off">
      <div class="form-group">
        <label for="usuario">Nombre de usuario</label>
        <input type="text" id="usuario" name="usuario" maxlength="80"
               value="<c:out value='${sessionScope.nombre_sugerido}' />"
               placeholder="Tu nombre visible en la app" required autofocus>
      </div>

      <div class="form-group">
        <label for="rol">Tipo de perfil</label>
        <select id="rol" name="rol" required
                style="padding: 10px 12px; border-radius: 8px; border: 1px solid #26FFFFFF; background: #12141A; color: #F8FAFC; font-size: 14px;">
          <option value="CLIENTE">Organizador (Busco y reservo espacios)</option>
          <option value="PROPIETARIO">Propietario (Publico y gestiono mis espacios)</option>
        </select>
      </div>

      <button type="submit" class="btn btn-primary">Continuar a EventPlace →</button>
    </form>
  </main>
</body>
</html>