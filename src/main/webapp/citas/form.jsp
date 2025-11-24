<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="../header.jsp" %>

<%
  com.famisalud.model.Cita cita = (com.famisalud.model.Cita) request.getAttribute("cita");
  java.util.List<com.famisalud.model.Paciente> pacientes = (java.util.List<com.famisalud.model.Paciente>) request.getAttribute("pacientes");
  java.util.List<com.famisalud.model.Medico> medicos = (java.util.List<com.famisalud.model.Medico>) request.getAttribute("medicos");
  boolean edit = (cita != null && cita.getIdCita() != 0);
%>

<div class="container mt-3">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5 class="card-title"><%= edit ? "Editar cita" : "Nueva cita" %></h5>

      <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
      </c:if>

      <form id="frmCita" action="${pageContext.request.contextPath}/citas" method="post">
        <% if (edit) { %>
          <input type="hidden" name="id_cita" value="<%= cita.getIdCita() %>"/>
        <% } else { %>
          <input type="hidden" name="id_cita" value=""/>
        <% } %>

        <div class="row g-2 mb-3">
          <div class="col-md-6">
            <label class="form-label">Paciente</label>
            <select name="id_paciente" class="form-select" required>
              <option value="">-- Seleccione --</option>
              <%
                if (pacientes != null) {
                  for (com.famisalud.model.Paciente p : pacientes) {
                    boolean sel = (cita != null && cita.getIdPaciente() == p.getIdPaciente());
              %>
                <option value="<%= p.getIdPaciente() %>" <%= sel ? "selected" : "" %>><%= p.getNombre() + " " + p.getApellido() %> (DNI: <%= p.getDni() %>)</option>
              <%  }
                }
              %>
            </select>
          </div>

          <div class="col-md-6">
            <label class="form-label">Médico</label>
            <select name="id_medico" class="form-select" required>
              <option value="">-- Seleccione --</option>
              <%
                if (medicos != null) {
                  for (com.famisalud.model.Medico m : medicos) {
                    boolean sel = (cita != null && cita.getIdMedico() == m.getIdMedico());
              %>
                <option value="<%= m.getIdMedico() %>" <%= sel ? "selected" : "" %>><%= m.getNombre() + " " + m.getApellido() %></option>
              <%  }
                }
              %>
            </select>
          </div>
        </div>

        <div class="row g-2 mb-3">
          <div class="col-md-4">
            <label class="form-label">Fecha</label>
            <input type="date" name="fecha" class="form-control" required value="<%= (cita != null && cita.getFecha() != null) ? cita.getFecha().toString() : "" %>"/>
          </div>
          <div class="col-md-4">
            <label class="form-label">Hora</label>
            <input type="time" name="hora" class="form-control" required value="<%= (cita != null && cita.getHora() != null) ? cita.getHora().toString().substring(0,5) : "" %>"/>
          </div>
          <div class="col-md-4">
            <label class="form-label">Estado</label>
            <select name="estado" class="form-select">
              <option value="Pendiente" <%= (cita != null && "Pendiente".equals(cita.getEstado())) ? "selected" : "" %>>Pendiente</option>
              <option value="Confirmada" <%= (cita != null && "Confirmada".equals(cita.getEstado())) ? "selected" : "" %>>Confirmada</option>
              <option value="Completada" <%= (cita != null && "Completada".equals(cita.getEstado())) ? "selected" : "" %>>Completada</option>
              <option value="Cancelada" <%= (cita != null && "Cancelada".equals(cita.getEstado())) ? "selected" : "" %>>Cancelada</option>
            </select>
          </div>
        </div>

        <div class="mb-3">
          <label class="form-label">Motivo</label>
          <textarea name="motivo" class="form-control" rows="3"><%= (cita != null && cita.getMotivo() != null) ? cita.getMotivo() : "" %></textarea>
        </div>

        <div class="text-end">
          <button id="btnGuardar" class="btn btn-primary" type="submit">Guardar</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/citas">Cancelar</a>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
