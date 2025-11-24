<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="../header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <h4 class="mb-0">Citas</h4>
  <a href="${pageContext.request.contextPath}/citas?action=new" class="btn btn-success btn-sm">
    <i class="fa-solid fa-plus me-1"></i> Nueva cita
  </a>
</div>

<c:if test="${not empty error}">
  <div class="alert alert-danger">${error}</div>
</c:if>

<div class="card shadow-sm">
  <div class="table-responsive">
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th>#</th><th>Paciente</th><th>Médico</th><th>Fecha</th><th>Hora</th><th>Estado</th><th>Acciones</th>
        </tr>
      </thead>
      <tbody>
        <%
          java.util.List<com.famisalud.model.Cita> citas = (java.util.List<com.famisalud.model.Cita>) request.getAttribute("citas");
          if (citas != null && !citas.isEmpty()) {
            for (com.famisalud.model.Cita c : citas) {
        %>
        <tr>
          <td><%= c.getIdCita() %></td>
          <td><%= c.getPacienteNombre() != null ? c.getPacienteNombre() : ("ID:"+c.getIdPaciente()) %></td>
          <td><%= c.getMedicoNombre() != null ? c.getMedicoNombre() : ("ID:"+c.getIdMedico()) %></td>
          <td><%= c.getFecha() %></td>
          <td><%= c.getHora() != null ? c.getHora().toString().substring(0,5) : "" %></td>
          <td><%= c.getEstado() %></td>
          <td>
            <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/citas?action=edit&id=<%= c.getIdCita() %>">Editar</a>
            <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/citas?action=delete&id=<%= c.getIdCita() %>" onclick="return confirm('¿Eliminar cita?')">Eliminar</a>
          </td>
        </tr>
        <%
            }
          } else {
        %>
        <tr><td colspan="7" class="text-center text-muted">No hay citas registradas.</td></tr>
        <% } %>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="../footer.jsp" %>
