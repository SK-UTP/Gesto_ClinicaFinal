<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../header.jsp" %>

<%
  com.famisalud.model.Factura factura = (com.famisalud.model.Factura) request.getAttribute("factura");
  java.util.List<com.famisalud.model.Paciente> pacientes = (java.util.List<com.famisalud.model.Paciente>) request.getAttribute("pacientes");
  java.util.List<com.famisalud.model.Cita> citas = (java.util.List<com.famisalud.model.Cita>) request.getAttribute("citas");
  String codigoAuto = (String) request.getAttribute("codigoAuto");
  boolean edit = (factura != null && factura.getIdFactura() != 0);
%>

<div class="container mt-3">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5 class="card-title mb-3"><%= edit ? "Editar factura" : "Nueva factura" %></h5>

      <form action="${pageContext.request.contextPath}/facturas" method="post">
        <input type="hidden" name="id_factura" value="<%= edit ? factura.getIdFactura() : "" %>"/>

        <div class="row g-2 mb-3">
          <div class="col-md-4">
            <label class="form-label">Código</label>
            <input name="codigo" class="form-control" value="<%= edit ? factura.getCodigo() : (codigoAuto != null ? codigoAuto : "") %>" required />
          </div>

          <div class="col-md-4">
            <label class="form-label">Paciente</label>
            <select name="id_paciente" class="form-select" required>
              <option value="">-- Seleccione paciente --</option>
              <%
                if (pacientes != null) {
                  for (com.famisalud.model.Paciente p : pacientes) {
                    boolean sel = (edit && factura.getIdPaciente() == p.getIdPaciente());
              %>
                <option value="<%= p.getIdPaciente() %>" <%= sel ? "selected" : "" %>><%= p.getNombre() + " " + p.getApellido() %></option>
              <%  }
                }
              %>
            </select>
          </div>

          <div class="col-md-4">
            <label class="form-label">Cita (opcional)</label>
            <select name="id_cita" class="form-select">
              <option value="">-- Ninguna --</option>
              <%
                if (citas != null) {
                  for (com.famisalud.model.Cita c : citas) {
                    boolean sel = (edit && factura.getIdCita() != null && factura.getIdCita().equals(c.getIdCita()));
              %>
                <option value="<%= c.getIdCita() %>" <%= sel ? "selected" : "" %>><%= "Cita " + c.getIdCita() + " | " + (c.getPacienteNombre() != null ? c.getPacienteNombre() : "Paciente ID:"+c.getIdPaciente()) + " - " + c.getFecha() %></option>
              <%  }
                }
              %>
            </select>
          </div>
        </div>

        <div class="row g-2 mb-3">
          <div class="col-md-4">
            <label class="form-label">Total</label>
            <input type="number" step="0.01" name="total" class="form-control" value="<%= edit && factura.getTotal()!=null ? factura.getTotal().toString() : "" %>" required />
          </div>

          <div class="col-md-4">
            <label class="form-label">Estado</label>
            <select name="estado" class="form-select">
              <option value="Pendiente" <%= edit && "Pendiente".equals(factura.getEstado()) ? "selected" : "" %>>Pendiente</option>
              <option value="Pagada" <%= edit && "Pagada".equals(factura.getEstado()) ? "selected" : "" %>>Pagada</option>
              <option value="Anulada" <%= edit && "Anulada".equals(factura.getEstado()) ? "selected" : "" %>>Anulada</option>
            </select>
          </div>

          <div class="col-md-4">
            <label class="form-label">Fecha (creación)</label>
            <input type="text" class="form-control" disabled value='<%= (edit && factura.getFecha()!=null) ? factura.getFecha().toString() : "" %>'/>
          </div>
        </div>

        <div class="text-end">
          <button class="btn btn-primary" type="submit">Guardar</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/facturas">Cancelar</a>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
