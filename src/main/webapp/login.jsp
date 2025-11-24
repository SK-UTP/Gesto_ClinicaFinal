<%@ page contentType="text/html;charset=UTF-8" %>
<!doctype html>
<html lang="es">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>FamiSalud | Ingreso</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
  <link href="assets/css/admin.css" rel="stylesheet">
</head>
<body class="bg-white d-flex align-items-center" style="min-height:100vh;">

<div class="container">
  <div class="row justify-content-center">
    <div class="col-12 col-md-6 col-lg-4">
      <div class="card shadow-sm mt-5">
        <div class="card-body">
          <h4 class="text-center mb-4 fw-bold text-primary">FamiSalud</h4>

          
          <form action="LoginServlet" method="post">
            <div class="mb-3">
              <label class="form-label">Usuario</label>
              <input class="form-control" name="usuario" placeholder="usuario" required autofocus>
            </div>
            <div class="mb-3">
              <label class="form-label">Contraseña</label>
              <input type="password" class="form-control" name="clave" placeholder="contraseña" required>
            </div>
            <button class="btn btn-primary w-100" type="submit">Ingresar</button>
          </form>

        
          <%
            String error = (String) request.getAttribute("error");
            if (error != null) {
          %>
            <div class="alert alert-danger mt-3"><%= error %></div>
          <% } %>

        </div>
      </div>
      <p class="text-muted small mt-2 text-center">Prototipo visual - no funcional</p>
    </div>
  </div>
</div>

</body>
</html>
