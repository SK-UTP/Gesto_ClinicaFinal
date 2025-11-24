<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="../header.jsp" %>
<%
  com.famisalud.model.Medico m = (com.famisalud.model.Medico) request.getAttribute("medico");
  boolean edit = (m != null);
%>
<div class="card shadow-sm">
  <div class="card-body">
    <h4 class="card-title mb-3"><%= edit ? "Editar Médico" : "Nuevo Médico" %></h4>
    <form action="medicos" method="post">
      <% if (edit) { %>
        <input type="hidden" name="id_medico" value="<%= m.getIdMedico() %>">
      <% } %>

      <div class="row mb-3">
        <div class="col-md-4">
          <label class="form-label">DNI</label>
          <input required name="dni" class="form-control" value="<%= edit ? m.getDni() : "" %>">
        </div>
        <div class="col-md-4">
          <label class="form-label">Nombre</label>
          <input required name="nombre" class="form-control" value="<%= edit ? m.getNombre() : "" %>">
        </div>
        <div class="col-md-4">
          <label class="form-label">Apellido</label>
          <input required name="apellido" class="form-control" value="<%= edit ? m.getApellido() : "" %>">
        </div>
      </div>

      <div class="row mb-3">
        <div class="col-md-6">
          <label class="form-label">Teléfono</label>
          <input name="telefono" class="form-control" value="<%= edit ? m.getTelefono() : "" %>">
        </div>
        <div class="col-md-6">
          <label class="form-label">Estado</label>
          <select name="estado" class="form-select">
            <option <%= edit && "Disponible".equals(m.getEstado()) ? "selected" : "" %>>Disponible</option>
            <option <%= edit && "En consulta".equals(m.getEstado()) ? "selected" : "" %>>En consulta</option>
            <option <%= edit && "Inactivo".equals(m.getEstado()) ? "selected" : "" %>>Inactivo</option>
          </select>
        </div>
      </div>

      <button type="submit" class="btn btn-primary">Guardar</button>
      <a href="medicos" class="btn btn-secondary">Cancelar</a>
    </form>
  </div>
</div>
<%@ include file="../footer.jsp" %>
