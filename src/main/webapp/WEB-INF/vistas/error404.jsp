<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>404 — Página no encontrada</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/app.css">
</head>
<body class="layout-centered">
  <main class="card">
    <span class="status-code">Error 404</span>
    <h1>Página no encontrada</h1>
    <p class="subtitle">La ruta solicitada no existe o ha sido movida.</p>
    <a href="${pageContext.request.contextPath}/" class="btn btn-primary">Volver al inicio</a>
  </main>
</body>
</html>