<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8">
  <title>Error - FamiSalud</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
  <div class="container py-5">
    <div class="card shadow-sm">
      <div class="card-body">
        <h3 class="text-danger">Error en la aplicación</h3>
        <p>Ocurrió un problema al procesar la solicitud.</p>
        <c:if test="${not empty error}">
          <div class="alert alert-warning"><strong>Detalle:</strong> ${error}</div>
        </c:if>
        <div class="mt-3">
          <a class="btn btn-primary" href="${pageContext.request.contextPath}/usuarios">Volver a usuarios</a>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/dashboard.jsp">Ir al dashboard</a>
          <a class="btn btn-light" href="${pageContext.request.contextPath}/login.jsp">Login</a>
        </div>
      </div>
    </div>
  </div>
</body>
</html>
