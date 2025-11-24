<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jsp" %>

<h2 class="h4 mb-3">Facturación</h2>
<p class="text-muted">Control de facturas emitidas y pagos.</p>

<div class="card shadow-sm">
  <div class="card-body p-0">
    <table class="table table-hover align-middle mb-0">
      <thead class="table-light">
        <tr>
          <th>ID</th>
          <th>Paciente</th>
          <th>Fecha</th>
          <th>Valor</th>
          <th>Estado</th>
          <th></th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>F001</td>
          <td>Juan Pérez</td>
          <td>2025-09-10</td>
          <td>$120.000</td>
          <td><span class="badge badge-status badge-confirmada">Pagada</span></td>
          <td><button class="btn btn-outline-secondary btn-sm"><i class="fa-solid fa-eye"></i></button></td>
        </tr>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="footer.jsp" %>
