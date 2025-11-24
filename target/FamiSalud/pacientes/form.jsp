<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="../header.jsp" %>

<h4 class="fw-bold mb-3">
  ${paciente != null ? "Editar paciente" : "Nuevo paciente"}
</h4>

<form action="${pageContext.request.contextPath}/pacientes" method="post" class="card p-4 shadow-sm">
  <input type="hidden" name="id" value="${paciente.idPaciente}" />

  <div class="row mb-3">
    <div class="col-md-6">
      <label class="form-label">DNI</label>
      <input name="dni" class="form-control" value="${paciente.dni}" required>
    </div>
    <div class="col-md-6">
      <label class="form-label">Correo</label>
      <input name="correo" type="email" class="form-control" value="${paciente.correo}">
    </div>
  </div>

  <div class="row mb-3">
    <div class="col-md-6">
      <label class="form-label">Nombre</label>
      <input name="nombre" class="form-control" value="${paciente.nombre}" required>
    </div>
    <div class="col-md-6">
      <label class="form-label">Apellido</label>
      <input name="apellido" class="form-control" value="${paciente.apellido}" required>
    </div>
  </div>

  <div class="row mb-3">
    <div class="col-md-6">
      <label class="form-label">Teléfono</label>
      <input name="telefono" class="form-control" value="${paciente.telefono}">
    </div>
    <div class="col-md-6">
      <label class="form-label">Dirección</label>
      <input name="direccion" class="form-control" value="${paciente.direccion}">
    </div>
  </div>

  <div class="text-end">
    <button class="btn btn-success"><i class="fa-solid fa-check me-1"></i> Guardar</button>
    <a href="${pageContext.request.contextPath}/pacientes" class="btn btn-secondary">Cancelar</a>
  </div>
</form>

<%@ include file="../footer.jsp" %>
