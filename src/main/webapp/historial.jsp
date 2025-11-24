<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jsp" %>

<h2 class="h4 mb-3">Historial Clínico</h2>
<p class="text-muted">Consulta de antecedentes y registros médicos de los pacientes.</p>

<div class="card shadow-sm">
  <div class="card-body">
    <form class="row g-3">
      <div class="col-md-6">
        <label class="form-label">Buscar por paciente</label>
        <input class="form-control" placeholder="Nombre o documento">
      </div>
      <div class="col-md-3 align-self-end">
        <button class="btn btn-success w-100"><i class="fa-solid fa-magnifying-glass me-1"></i>Buscar</button>
      </div>
    </form>
  </div>
</div>

<div class="mt-4">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5>Paciente: Juan Pérez</h5>
      <p><strong>Última atención:</strong> 02/09/2025</p>
      <hr>
      <ul class="list-group">
        <li class="list-group-item">
          <strong>Consulta:</strong> Control general<br>
          <small>Diagnóstico: Buen estado general.</small>
        </li>
        <li class="list-group-item">
          <strong>Consulta:</strong> Odontología<br>
          <small>Diagnóstico: Limpieza dental realizada.</small>
        </li>
      </ul>
    </div>
  </div>
</div>

<%@ include file="footer.jsp" %>
