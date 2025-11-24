<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ include file="../header.jsp" %>

<c:set var="u" value="${usuario}" />
<div class="container mt-3">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5 class="card-title">${u.idUsuario == 0 ? 'Nuevo usuario' : 'Editar usuario'}</h5>

      <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
      </c:if>

      <form action="${pageContext.request.contextPath}/usuarios" method="post">
        <input type="hidden" name="id_usuario" value="${u.idUsuario}" />

        <div class="mb-3">
          <label class="form-label">Usuario</label>
          <input type="text" name="username" class="form-control" value="${u.username}" required>
        </div>

        <div class="mb-3">
          <label class="form-label">Contraseña</label>
          <input type="password" name="password" class="form-control"
                 <c:if test="${u.idUsuario != 0}">placeholder="Dejar vacío para conservar"</c:if>>
          <c:if test="${u.idUsuario != 0}">
            <div class="form-text">Dejar vacío para conservar la contraseña actual.</div>
          </c:if>
        </div>

        <div class="mb-3">
          <label class="form-label">Nombre completo</label>
          <input type="text" name="nombre_completo" class="form-control" value="${u.nombreCompleto}">
        </div>

        <div class="mb-3">
          <label class="form-label">Email</label>
          <input type="email" name="email" class="form-control" value="${u.email}">
        </div>

        <div class="mb-3">
          <label class="form-label">Rol</label>
          <select name="rol" class="form-select" required>
            <option value="">-- seleccionar --</option>
            <option value="Administrador" ${u.rol == 'Administrador' ? 'selected' : ''}>Administrador</option>
            <option value="Medico" ${u.rol == 'Medico' ? 'selected' : ''}>Médico</option>
            <option value="Recepcionista" ${u.rol == 'Recepcionista' ? 'selected' : ''}>Recepcionista</option>
          </select>
        </div>

        <div class="text-end">
          <button class="btn btn-primary" type="submit">Guardar</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/usuarios">Cancelar</a>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
