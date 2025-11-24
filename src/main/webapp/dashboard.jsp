<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="header.jsp" %>

<!-- contenedor para toasts (Bootstrap) -->
<div id="toastsContainer" class="position-fixed top-0 end-0 p-3" style="z-index: 1080;"></div>

<div class="d-flex justify-content-between align-items-center mb-3">
  <div>
    <h2 class="h4 mb-0">Citas</h2>
    <small class="text-muted">Administra las citas programadas</small>
  </div>
  <div>
    <c:if test="${not empty sessionScope.usuario && sessionScope.usuario.rol == 'Administrador'}">
      <a class="btn btn-outline-primary btn-sm me-2" href="${pageContext.request.contextPath}/usuarios">
        <i class="fa-solid fa-users me-1"></i> Usuarios
      </a>
    </c:if>

    <button class="btn btn-success btn-sm me-2" id="btnNew" data-bs-toggle="modal" data-bs-target="#modalNew">
      <i class="fa-solid fa-plus me-1"></i> Nueva
    </button>

    <button class="btn btn-outline-secondary btn-sm" id="btnExport">
      <i class="fa-solid fa-file-export me-1"></i> Exportar
    </button>
  </div>
</div>

<!-- (Aquí sigue todo el contenido de tarjetas y agenda que ya tenías) -->
<div class="row g-3 mb-3 align-items-center">
  <div class="col-md-6">
    <div class="input-group shadow-sm">
      <span class="input-group-text bg-white"><i class="fa-solid fa-magnifying-glass"></i></span>
      <input id="searchInput" class="form-control" placeholder="Buscar por paciente o médico">
      <button class="btn btn-outline-secondary" id="clearSearch" title="Limpiar"><i class="fa-solid fa-xmark"></i></button>
    </div>
  </div>
  <div class="col-md-3">
    <select id="filterState" class="form-select shadow-sm">
      <option value="">Todos los estados</option>
      <option value="confirmada">Confirmada</option>
      <option value="pendiente">Pendiente</option>
      <option value="cancelada">Cancelada</option>
    </select>
  </div>
  <div class="col-md-3 text-end">
    <small class="text-muted">Última actualización: <span id="lastUpdate">hace 2 min</span></small>
  </div>
</div>

<!-- Panel numérico (usa variables enviadas por DashboardServlet) -->
<div class="row g-3 mb-4">
  <div class="col-md-3">
    <div class="card shadow-sm">
      <div class="card-body">
        <small class="text-muted">Citas hoy</small>
        <h4 class="mb-0" data-target="${citasHoy}">${citasHoy}</h4>
      </div>
    </div>
  </div>
  <div class="col-md-3">
    <div class="card shadow-sm">
      <div class="card-body">
        <small class="text-muted">Pacientes</small>
        <h4 class="mb-0" data-target="${totalPacientes}">${totalPacientes}</h4>
      </div>
    </div>
  </div>
  <div class="col-md-3">
    <div class="card shadow-sm">
      <div class="card-body">
        <small class="text-muted">En consulta</small>
        <h4 class="mb-0 text-warning" data-target="${medicosEnConsulta}">${medicosEnConsulta}</h4>
      </div>
    </div>
  </div>
  <div class="col-md-3">
    <div class="card shadow-sm">
      <div class="card-body">
        <small class="text-muted">No-show</small>
        <h4 class="mb-0 text-danger" data-target="${noShow}">${noShow}</h4>
      </div>
    </div>
  </div>
</div>

<!-- AGENDA DEL DÍA (SIN ACCIONES) -->
<div class="row mb-4">
  <div class="col-12">
    <div class="card shadow-sm">
      <div class="card-body">
        <div class="d-flex justify-content-between align-items-center mb-3">
          <div>
            <h5 class="mb-0">Agenda del día</h5>
            <small class="text-muted">Próximas citas (hoy)</small>
          </div>
          <div>
            <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/citas">
              Ver todas las citas
            </a>
          </div>
        </div>

        <c:choose>
          <c:when test="${not empty agendaHoy}">
            <div class="table-responsive">
              <table class="table mb-0">
                <thead class="table-light">
                  <tr>
                    <th>Hora</th>
                    <th>Paciente</th>
                    <th>Médico</th>
                    <th>Motivo</th>
                    <th>Estado</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="c" items="${agendaHoy}">
                    <tr>
                      <td><c:out value="${c.hora}"/></td>
                      <td><c:out value="${c.pacienteNombre}"/></td>
                      <td><c:out value="${c.medicoNombre}"/></td>
                      <td><c:out value="${c.motivo}"/></td>
                      <td>
                        <span class="badge ${c.estado == 'Confirmada' ? 'bg-success' : (c.estado == 'Pendiente' ? 'bg-warning' : 'bg-secondary')}">
                          <c:out value="${c.estado}"/>
                        </span>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:when>
          <c:otherwise>
            <div class="text-center py-4">
              <small class="text-muted">No hay citas programadas para hoy.</small>
            </div>
          </c:otherwise>
        </c:choose>

      </div>
    </div>
  </div>
</div>

<!-- Tabla principal (igual que antes) -->
<div class="card shadow-sm">
  <div class="card-body p-0">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0" id="citasTable">
        <thead class="table-light">
          <tr>
            <th>Paciente</th>
            <th>Médico</th>
            <th>Fecha</th>
            <th>Hora</th>
            <th>Estado</th>
            <th style="width:120px">Acciones</th>
          </tr>
        </thead>
        <tbody id="tableBody">
          <!-- rows injected by JS (si usas) o renderizados en JSTL si lo prefieres -->
        </tbody>
      </table>
    </div>
  </div>
</div>

<div class="mt-3 text-end">
  <small class="text-muted">Mostrando <span id="shownCount">0</span> registros</small>
</div>

<!-- modal nueva cita (igual) -->
<div class="modal fade" id="modalNew" tabindex="-1" aria-hidden="true"> ... </div>

<%@ include file="footer.jsp" %>

<!-- PASAMOS las alertas al JS en forma de arrays de strings -->
<script>
  window.alertsData = {
    overbooked: [
      <c:forEach var="m" items="${alerts_overbooked}">
        "<c:out value='${m}'/>"${fn:contains(fn:join(alerts_overbooked, ','), m) ? '' : ''}<c:if test='${!fn:endsWith(m, "")}'>,</c:if>
      </c:forEach>
    ],
    overdue: [
      <c:forEach var="m" items="${alerts_overdue}">
        "<c:out value='${m}'/>"<c:if test='${!fn:endsWith(m, "")}'>,</c:if>
      </c:forEach>
    ],
    upcoming: [
      <c:forEach var="m" items="${alerts_upcoming}">
        "<c:out value='${m}'/>"<c:if test='${!fn:endsWith(m, "")}'>,</c:if>
      </c:forEach>
    ],
    noshow: [
      <c:forEach var="m" items="${alerts_noshow}">
        "<c:out value='${m}'/>"<c:if test='${!fn:endsWith(m, "")}'>,</c:if>
      </c:forEach>
    ],
    newpatients: [
      <c:forEach var="m" items="${alerts_newpatients}">
        "<c:out value='${m}'/>"<c:if test='${!fn:endsWith(m, "")}'>,</c:if>
      </c:forEach>
    ]
  };
</script>

<!-- JS: animación de contadores -->
<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
<!-- JS: alertas toasts -->
<script src="${pageContext.request.contextPath}/assets/js/alerts.js"></script>
