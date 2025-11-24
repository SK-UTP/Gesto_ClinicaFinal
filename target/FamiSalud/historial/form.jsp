<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../header.jsp" %>

<%
  com.famisalud.model.HistorialClinico hist = (com.famisalud.model.HistorialClinico) request.getAttribute("historial");
  java.util.List<com.famisalud.model.Paciente> pacientes = (java.util.List<com.famisalud.model.Paciente>) request.getAttribute("pacientes");
  java.util.List<com.famisalud.model.Medico> medicos = (java.util.List<com.famisalud.model.Medico>) request.getAttribute("medicos");
  boolean edit = (hist != null && hist.getIdHistorial() != 0);
%>

<div class="container mt-3">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5 class="card-title"><%= edit ? "Editar historial" : "Nuevo historial clínico" %></h5>

      <form action="${pageContext.request.contextPath}/historial" method="post">
        <input type="hidden" name="id_historial" value="<%= edit ? hist.getIdHistorial() : "" %>" />

        <div class="row g-2 mb-3">
          <div class="col-md-6">
            <label class="form-label">Paciente</label>
            <select name="id_paciente" class="form-select" required>
              <option value="">-- Seleccione --</option>
              <%
                if (pacientes != null) {
                  for (com.famisalud.model.Paciente p : pacientes) {
                    boolean sel = (hist != null && hist.getIdPaciente() == p.getIdPaciente());
              %>
                <option value="<%= p.getIdPaciente() %>" <%= sel ? "selected" : "" %>><%= p.getNombre() + " " + p.getApellido() %></option>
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
                    boolean sel = (hist != null && hist.getIdMedico() == m.getIdMedico());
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
            <input type="date" name="fecha" class="form-control" required value="<%= (hist != null && hist.getFecha() != null) ? hist.getFecha().toString() : "" %>"/>
          </div>
          <div class="col-md-4">
            <label class="form-label">Estado</label>
            <select name="estado" class="form-select">
              <option value="Completado" <%= (hist != null && "Completado".equals(hist.getEstado())) ? "selected" : "" %>>Completado</option>
              <option value="Pendiente" <%= (hist != null && "Pendiente".equals(hist.getEstado())) ? "selected" : "" %>>Pendiente</option>
            </select>
          </div>
          <div class="col-md-4">
            <label class="form-label">Observaciones (opcional)</label>
            <input name="observaciones" class="form-control" value="<%= hist != null ? hist.getObservaciones() : "" %>"/>
          </div>
        </div>

        <div class="mb-3">
          <label class="form-label">Diagnóstico</label>
          <textarea name="diagnostico" class="form-control" rows="3" required><%= hist != null ? hist.getDiagnostico() : "" %></textarea>
        </div>

        <div class="mb-3">
          <label class="form-label">Tratamiento</label>
          <textarea name="tratamiento" class="form-control" rows="3"><%= hist != null ? hist.getTratamiento() : "" %></textarea>
        </div>

        <div class="text-end">
          <button class="btn btn-primary" type="submit">Guardar</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/historial">Cancelar</a>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
