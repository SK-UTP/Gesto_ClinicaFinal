<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <div>
    <h4 class="mb-0">Reportes</h4>
    <small class="text-muted">Plantillas y generación de reportes</small>
  </div>
  <div>
    <a href="${pageContext.request.contextPath}/reportes?action=new" class="btn btn-success btn-sm">
      <i class="fa-solid fa-plus me-1"></i> Nueva plantilla
    </a>
  </div>
</div>

<div class="card shadow-sm">
  <div class="table-responsive">
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th>#</th>
          <th>Nombre</th>
          <th>Tipo</th>
          <th>Creado por</th>
          <th>Creado en</th>
          <th style="width:220px">Acciones</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="r" items="${reportes}">
          <tr>
            <td>${r.idReporte}</td>
            <td><c:out value="${r.nombre}"/></td>
            <td><c:out value="${r.tipo}"/></td>
            <td><c:out value="${r.creadoPor}"/></td>
            <td><c:out value="${r.creadoEn}"/></td>
            <td>
              <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/reportes?action=generate&id=${r.idReporte}">Generar</a>
              <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/reportes?action=delete&id=${r.idReporte}" onclick="return confirm('¿Eliminar plantilla?')">Eliminar</a>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="../footer.jsp" %>
