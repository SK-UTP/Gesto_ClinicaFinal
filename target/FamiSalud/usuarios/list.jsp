<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="../header.jsp" %>

<div class="container mt-3">
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h4 class="m-0">Usuarios</h4>
    <div>
      <c:if test="${sessionScope.usuario != null && sessionScope.usuario.rol == 'Administrador'}">
        <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/usuarios?action=new">Nuevo</a>
      </c:if>
    </div>
  </div>

  <c:if test="${not empty error}">
    <div class="alert alert-danger">${error}</div>
  </c:if>

  <div class="card shadow-sm">
    <div class="card-body p-0">
      <table class="table table-striped mb-0">
        <thead class="table-light">
          <tr>
            <th>ID</th><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Email</th><th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          <c:choose>
            <c:when test="${not empty usuarios}">
              <c:forEach var="u" items="${usuarios}">
                <tr>
                  <td>${u.idUsuario}</td>
                  <td>${u.username}</td>
                  <td>${u.nombreCompleto}</td>
                  <td>${u.rol}</td>
                  <td>${u.email}</td>
                  <td>
                    <c:if test="${sessionScope.usuario != null && sessionScope.usuario.rol == 'Administrador'}">
                      <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/usuarios?action=edit&id=${u.idUsuario}">Editar</a>
                      <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/usuarios?action=delete&id=${u.idUsuario}" onclick="return confirm('¿Eliminar usuario?');">Eliminar</a>
                    </c:if>
                  </td>
                </tr>
              </c:forEach>
            </c:when>
            <c:otherwise>
              <tr><td colspan="6" class="text-center text-muted">No hay usuarios registrados.</td></tr>
            </c:otherwise>
          </c:choose>
        </tbody>
      </table>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
