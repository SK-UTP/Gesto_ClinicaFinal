<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jsp" %>

<h2 class="h4 mb-3">Gestión de Citas</h2>
<p class="text-muted mb-4">Listado completo de citas médicas programadas.</p>

<div class="card shadow-sm">
  <div class="card-body">
    <table class="table table-hover align-middle">
      <thead class="table-light">
        <tr>
          <th>ID</th>
          <th>Paciente</th>
          <th>Médico</th>
          <th>Fecha</th>
          <th>Hora</th>
          <th>Estado</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>CT001</td>
          <td>Juan Pérez</td>
          <td>Dr. Luis García</td>
          <td>2025-10-12</td>
          <td>09:30</td>
          <td><span class="badge badge-status badge-confirmada">Confirmada</span></td>
        </tr>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="footer.jsp" %>
