<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="../header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <div>
    <h4 class="mb-0">Historial Clínico</h4>
    <small class="text-muted">Registros de consultas y tratamientos</small>
  </div>
  <div>
    <a href="${pageContext.request.contextPath}/historial?action=new" class="btn btn-success btn-sm">
      <i class="fa-solid fa-plus me-1"></i> Nuevo registro
    </a>
  </div>
</div>

<div class="card shadow-sm">
  <div class="table-responsive">
    <table class="table table-hover mb-0">
      <thead class="table-light">
        <tr>
          <th>#</th>
          <th>Paciente</th>
          <th>Médico</th>
          <th>Fecha</th>
          <th>Diagnóstico</th>
          <th>Estado</th>
          <th style="width:130px">Acciones</th>
        </tr>
      </thead>
      <tbody>
        <c:choose>
          <c:when test="${not empty lista}">
            <c:forEach var="h" items="${lista}">
              <tr>
                <td>${h.idHistorial}</td>
                <td><c:out value="${h.idPaciente}"/></td>
                <td><c:out value="${h.idMedico}"/></td>
                <td><c:out value="${h.fecha}"/></td>
                <td><c:out value="${fn:length(h.diagnostico) > 60 ? fn:substring(h.diagnostico,0,60) + '...' : h.diagnostico}"/></td>
                <td><c:out value="${h.estado}"/></td>
                <td>
                  <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/historial?action=edit&id=${h.idHistorial}">Editar</a>
                  <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/historial?action=delete&id=${h.idHistorial}" onclick="return confirm('¿Eliminar registro?')">Eliminar</a>
                </td>
              </tr>
            </c:forEach>
          </c:when>
          <c:otherwise>
            <tr><td colspan="7" class="text-center text-muted">No hay registros de historial clínico.</td></tr>
          </c:otherwise>
        </c:choose>
      </tbody>
    </table>
  </div>
</div>

<%@ include file="../footer.jsp" %>
