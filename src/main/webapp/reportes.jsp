<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jsp" %>

<h2 class="h4 mb-3">Reportes</h2>
<p class="text-muted">Indicadores generales del sistema</p>

<div class="row g-3">
  <div class="col-md-4">
    <div class="card shadow-sm text-center">
      <div class="card-body">
        <i class="fa-solid fa-user-injured text-success fs-3 mb-2"></i>
        <h5>Pacientes registrados</h5>
        <h4>245</h4>
      </div>
    </div>
  </div>
  <div class="col-md-4">
    <div class="card shadow-sm text-center">
      <div class="card-body">
        <i class="fa-solid fa-calendar-check text-primary fs-3 mb-2"></i>
        <h5>Citas este mes</h5>
        <h4>128</h4>
      </div>
    </div>
  </div>
  <div class="col-md-4">
    <div class="card shadow-sm text-center">
      <div class="card-body">
        <i class="fa-solid fa-chart-line text-warning fs-3 mb-2"></i>
        <h5>No-show (%)</h5>
        <h4>3.5%</h4>
      </div>
    </div>
  </div>
</div>

<%@ include file="footer.jsp" %>
