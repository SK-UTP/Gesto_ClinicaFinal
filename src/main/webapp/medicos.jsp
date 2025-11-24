<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <div>
    <h2 class="h4 mb-0">Médicos</h2>
    <small class="text-muted">Gestión de médicos y especialidades</small>
  </div>
  <button class="btn btn-success btn-sm" data-bs-toggle="modal" data-bs-target="#modalMedico">
    <i class="fa-solid fa-user-doctor me-1"></i> Nuevo médico
  </button>
</div>

<div class="card shadow-sm">
  <div class="card-body p-0">
    <table class="table table-hover align-middle mb-0">
      <thead class="table-light">
        <tr>
          <th>ID</th>
          <th>Nombre</th>
          <th>Especialidad</th>
          <th>Teléfono</th>
          <th>Correo</th>
          <th style="width:120px">Acciones</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>M001</td>
          <td>Dr. Luis García</td>
          <td>Medicina General</td>
          <td>3109998877</td>
          <td>lgarcia@example.com</td>
          <td>
            <button class="btn btn-sm btn-outline-secondary me-1"><i class="fa-solid fa-pen"></i></button>
            <button class="btn btn-sm btn-danger"><i class="fa-solid fa-trash"></i></button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</div>

<!-- Modal médico -->
<div class="modal fade" id="modalMedico" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title">Nuevo Médico</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
      </div>
      <div class="modal-body">
        <form>
          <div class="mb-2">
            <label class="form-label">Nombre completo</label>
            <input class="form-control" required>
          </div>
          <div class="mb-2">
            <label class="form-label">Especialidad</label>
            <input class="form-control" required>
          </div>
          <div class="mb-2">
            <label class="form-label">Teléfono</label>
            <input class="form-control">
          </div>
          <div class="mb-2">
            <label class="form-label">Correo electrónico</label>
            <input type="email" class="form-control">
          </div>
          <div class="mt-3 text-end">
            <button class="btn btn-success">Guardar</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="footer.jsp" %>
