<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <div>
    <h4 class="mb-0">Facturación</h4>
    <small class="text-muted">Facturas generadas</small>
  </div>
  <div>
    <a href="${pageContext.request.contextPath}/facturas?action=new" class="btn btn-success btn-sm">
      <i class="fa-solid fa-plus me-1"></i> Nueva factura
    </a>
  </div>
</div>

<div class="card shadow-sm">
  <div class="table-responsive">
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th>#</th>
          <th>Código</th>
          <th>Paciente</th>
          <th>Cita</th>
          <th>Total</th>
          <th>Fecha</th>
          <th>Estado</th>
          <th style="width:200px">Acciones</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="f" items="${facturas}">
          <tr>
            <td>${f.idFactura}</td>
            <td>${f.codigo}</td>
            <td><c:out value="${f.pacienteNombre}"/></td>
            <td><c:out value="${f.citaInfo}"/></td>
            <td><c:out value="${f.total}"/></td>
            <td><c:out value="${f.fecha}"/></td>
            <td><c:out value="${f.estado}"/></td>
            <td>
              <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/facturas?action=edit&id=${f.idFactura}">Editar</a>

              <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/pagos?action=byFactura&id_factura=${f.idFactura}">Pagos</a>

              <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/facturas?action=delete&id=${f.idFactura}" onclick="return confirm('¿Eliminar factura?')">Eliminar</a>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="../footer.jsp" %>
