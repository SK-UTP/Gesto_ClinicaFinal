<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../header.jsp" %>

<div class="container mt-3">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5 class="card-title mb-3">Nueva plantilla de reporte</h5>

      <form action="${pageContext.request.contextPath}/reportes" method="post">
        <div class="mb-3">
          <label class="form-label">Nombre</label>
          <input name="nombre" class="form-control" required />
        </div>

        <div class="mb-3">
          <label class="form-label">Tipo</label>
          <select name="tipo" class="form-select" required>
            <option value="">-- Seleccione tipo --</option>
            <option value="Pacientes">Pacientes</option>
            <option value="Citas">Citas</option>
            <option value="Facturacion">Facturacion</option>
            <option value="Medicos">Medicos</option>
            <option value="Personalizado">Personalizado (DESHABILITADO)</option>
          </select>
        </div>

        <div class="mb-3">
          <label class="form-label">Parámetros (opcional)</label>
          <textarea name="parametros" class="form-control" rows="3" placeholder="Filtros JSON o texto (opcional)"></textarea>
        </div>

        <div class="text-end">
          <button class="btn btn-primary" type="submit">Guardar plantilla</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/reportes">Cancelar</a>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
