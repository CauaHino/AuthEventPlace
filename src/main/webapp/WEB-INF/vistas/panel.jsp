<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Panel privado</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body>
  <header class="topbar">
    <div class="topbar-inner">
      <strong>Panel privado</strong>
      <form method="post" action="${pageContext.request.contextPath}/logout" id="logoutForm">
        <input type="hidden" name="csrf" value="<c:out value='${csrf}' />">
        <button type="submit" class="btn btn-secondary" id="logoutBtn">Cerrar sesión</button>
      </form>
    </div>
  </header>

  <main class="main-container">
    <section class="card card-wide">
      <h1>Bienvenido, <c:out value="${usuario}" /></h1>
      <p class="subtitle">
        Rol asignado:
        <span class="badge">
          <c:out value="${not empty rol ? rol : 'Sin rol'}" />
        </span>
      </p>
    </section>
  </main>

  <script>
    document.getElementById('logoutForm').addEventListener('submit', function () {
      const btn = document.getElementById('logoutBtn');
      btn.disabled = true;
      btn.textContent = 'Cerrando sesión...';
    });
  </script>
</body>
</html>