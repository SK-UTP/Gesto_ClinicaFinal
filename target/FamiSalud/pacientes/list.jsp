<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="../header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <h4 class="fw-bold">Pacientes</h4>
  <a href="${pageContext.request.contextPath}/pacientes?action=new" class="btn btn-success btn-sm">
    <i class="fa-solid fa-plus me-1"></i> Nuevo paciente
  </a>
</div>

<table class="table table-hover shadow-sm">
  <thead class="table-light">
    <tr>
      <th>ID</th>
      <th>DNI</th>
      <th>Nombre</th>
      <th>Apellido</th>
      <th>Teléfono</th>
      <th>Correo</th>
      <th>Acciones</th>
    </tr>
  </thead>
  <tbody>
    <c:forEach var="p" items="${listaPacientes}">
      <tr>
        <td>${p.idPaciente}</td>
        <td>${p.dni}</td>
        <td>${p.nombre}</td>
        <td>${p.apellido}</td>
        <td>${p.telefono}</td>
        <td>${p.correo}</td>
        <td>
          <a href="${pageContext.request.contextPath}/pacientes?action=edit&id=${p.idPaciente}" class="btn btn-warning btn-sm"><i class="fa-solid fa-pen"></i></a>
          <a href="${pageContext.request.contextPath}/pacientes?action=delete&id=${p.idPaciente}" class="btn btn-danger btn-sm" onclick="return confirm('¿Eliminar paciente?')"><i class="fa-solid fa-trash"></i></a>
        </td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<%@ include file="../footer.jsp" %>
