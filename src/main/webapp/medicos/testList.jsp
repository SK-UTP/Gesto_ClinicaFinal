<%@ page contentType="text/html; charset=UTF-8" import="java.sql.*, com.famisalud.util.Conexion, java.io.StringWriter, java.io.PrintWriter" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8"/>
  <title>Prueba Listar Médicos (testList)</title>
  <link href="${pageContext.request.contextPath}/assets/css/admin.css" rel="stylesheet">
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="p-4">
  <div class="container">
    <h3>Prueba: Listar médicos desde DB</h3>

    <%
      Connection conn = null;
      PreparedStatement ps = null;
      ResultSet rs = null;
      try {
          conn = Conexion.getConnection();
          out.println("<div class='alert alert-success'>Conexión obtenida OK</div>");
          String sql = "SELECT id_medico, dni, nombre, apellido, telefono, estado FROM medico ORDER BY id_medico";
          ps = conn.prepareStatement(sql);
          rs = ps.executeQuery();

          out.println("<table class='table table-bordered'>");
          out.println("<thead><tr><th>ID</th><th>DNI</th><th>Nombre</th><th>Apellido</th><th>Teléfono</th><th>Estado</th></tr></thead>");
          out.println("<tbody>");
          boolean any = false;
          while (rs.next()) {
              any = true;
              out.println("<tr>");
              out.println("<td>" + rs.getInt("id_medico") + "</td>");
              out.println("<td>" + rs.getString("dni") + "</td>");
              out.println("<td>" + rs.getString("nombre") + "</td>");
              out.println("<td>" + rs.getString("apellido") + "</td>");
              out.println("<td>" + rs.getString("telefono") + "</td>");
              out.println("<td>" + rs.getString("estado") + "</td>");
              out.println("</tr>");
          }
          if (!any) {
              out.println("<tr><td colspan='6' class='text-center text-muted'>No hay registros en la tabla medico</td></tr>");
          }
          out.println("</tbody></table>");

      } catch (Exception e) {
          out.println("<div class='alert alert-danger'>ERROR: " + e.getClass().getName() + " - " + e.getMessage() + "</div>");
          // convertir stacktrace a texto simple
          StringWriter sw = new StringWriter();
          e.printStackTrace(new PrintWriter(sw));
          String stack = sw.toString().replace("<", "&lt;").replace(">", "&gt;");
          out.println("<pre style='white-space:pre-wrap; background:#f8f9fa; padding:10px; border-radius:4px;'>" + stack + "</pre>");
      } finally {
          try { if (rs != null) rs.close(); } catch (Exception ignored) {}
          try { if (ps != null) ps.close(); } catch (Exception ignored) {}
          try { if (conn != null) conn.close(); } catch (Exception ignored) {}
      }
    %>

  </div>
</body>
</html>
