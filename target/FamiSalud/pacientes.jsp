<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-3">
  <div>
    <h2 class="h4 mb-0">Pacientes</h2>
    <small class="text-muted">Registro y administración de pacientes</small>
  </div>
  <button class="btn btn-success btn-sm" data-bs-toggle="modal" data-bs-target="#modalPaciente">
    <i class="fa-solid fa-user-plus me-1"></i> Nuevo paciente
  </button>
</div>

<div class="card shadow-sm">
  <div class="card-body p-0">
    <div class="table-responsive">
      <table class="table table-hover align-middle mb-0">
        <thead class="table-light">
          <tr>
            <th>Documento</th>
            <th>Nombre</th>
            <th>Teléfono</th>
            <th>Correo</th>
            <th>Fecha registro</th>
            <th style="width:120px">Acciones</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td>1023456789</td>
            <td>Juan Pérez</td>
            <td>3014567890</td>
            <td>juanp@example.com</td>
            <td>2025-08-20</td>
            <td>
              <button class="btn btn-sm btn-outline-secondary me-1"><i class="fa-solid fa-pen"></i></button>
              <button class="btn btn-sm btn-danger"><i class="fa-solid fa-trash"></i></button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</div>


<div class="modal fade" id="modalPaciente" tabindex="-1" aria-hidden="true">
  <div class="modal-dialog modal-dialog-centered">
    <div class="modal-content">
      <div class="modal-header">
        <h5 class="modal-title">Nuevo Paciente</h5>
        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Cerrar"></button>
      </div>
      <div class="modal-body">
        <form>
          <div class="mb-2">
            <label class="form-label">Documento</label>
            <input class="form-control" required>
          </div>
          <div class="mb-2">
            <label class="form-label">Nombre completo</label>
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
            <button type="submit" class="btn btn-success">Guardar</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</div>

<%@ include file="footer.jsp" %>
