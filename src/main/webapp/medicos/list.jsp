<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="../header.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h2 class="h4 mb-0">Médicos</h2>
  <a href="medicos?action=new" class="btn btn-success btn-sm"><i class="fa fa-plus"></i> Nuevo</a>
</div>

<table class="table table-hover align-middle">
  <thead class="table-light">
    <tr>
      <th>ID</th><th>DNI</th><th>Nombre</th><th>Teléfono</th><th>Estado</th><th>Acciones</th>
    </tr>
  </thead>
  <tbody>
    <%
      java.util.List<com.famisalud.model.Medico> lista =
        (java.util.List<com.famisalud.model.Medico>) request.getAttribute("lista");
      if (lista != null && !lista.isEmpty()) {
        for (com.famisalud.model.Medico m : lista) {
    %>
      <tr>
        <td><%= m.getIdMedico() %></td>
        <td><%= m.getDni() %></td>
        <td><%= m.getNombreCompleto() %></td>
        <td><%= m.getTelefono() %></td>
        <td><%= m.getEstado() %></td>
        <td>
          <a href="medicos?action=edit&id=<%= m.getIdMedico() %>" class="btn btn-sm btn-outline-primary"><i class="fa fa-pen"></i></a>
          <a href="medicos?action=delete&id=<%= m.getIdMedico() %>" class="btn btn-sm btn-outline-danger" onclick="return confirm('¿Eliminar médico?')"><i class="fa fa-trash"></i></a>
        </td>
      </tr>
    <%
        }
      } else {
    %>
      <tr><td colspan="6" class="text-center text-muted">No hay médicos registrados</td></tr>
    <% } %>
  </tbody>
</table>
<%@ include file="../footer.jsp" %>
