<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width,initial-scale=1">
  <title>FamiSalud</title>

  <!-- Bootstrap 5 -->
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
  <!-- FontAwesome -->
  <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
  <!-- Inter -->
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;600;700&display=swap" rel="stylesheet">

  <!-- App styles -->
  <link href="assets/css/admin.css" rel="stylesheet">
</head>

<body class="bg-white text-body">
<div class="app-shell d-flex">

  <!-- SIDEBAR -->
  <aside class="sidebar bg-white text-dark d-flex flex-column p-3 border-end">
    <a href="${pageContext.request.contextPath}/dashboard" class="d-flex align-items-center mb-3 text-decoration-none text-dark">
      <span class="logo rounded-circle bg-success me-2 d-inline-flex align-items-center justify-content-center text-white">
        <i class="fa-solid fa-heart-pulse"></i>
      </span>
      <span class="fs-5 fw-bold">FamiSalud</span>
    </a>

    <div class="user-card d-flex align-items-center p-2 mb-3 rounded-2">
      <div class="avatar bg-primary text-white rounded-circle d-inline-flex align-items-center justify-content-center me-2">A</div>
      <div>
        <div class="fw-semibold">
          ${sessionScope.usuario != null ? sessionScope.usuario.nombreCompleto : 'Invitado'}
        </div>
        <small class="text-muted">
          ${sessionScope.usuario != null ? sessionScope.usuario.rol : 'Sin rol'}
        </small>
      </div>
    </div>

    <hr class="my-2">

    <!-- 📋 Menú lateral -->
    <ul class="nav nav-pills flex-column mb-auto" id="mainNav">
      <li class="nav-item">
        <a href="${pageContext.request.contextPath}/dashboard" class="nav-link text-dark">
          <i class="fa-solid fa-gauge me-2"></i>Dashboard
        </a>
      </li>

      <li>
        <a href="${pageContext.request.contextPath}/pacientes" class="nav-link text-dark">
          <i class="fa-solid fa-user-injured me-2"></i>Pacientes
        </a>
      </li>

      <li>
        <a href="${pageContext.request.contextPath}/medicos" class="nav-link text-dark">
          <i class="fa-solid fa-user-doctor me-2"></i>Médicos
        </a>
      </li>

      <li>
        <a href="${pageContext.request.contextPath}/citas" class="nav-link text-dark">
          <i class="fa-solid fa-calendar-check me-2"></i>Citas
        </a>
      </li>

      <li>
        <a href="${pageContext.request.contextPath}/historial" class="nav-link text-dark">
          <i class="fa-solid fa-file-medical me-2"></i>Historial
        </a>
      </li>

      <li>
        <a href="${pageContext.request.contextPath}/facturacion" class="nav-link text-dark">
          <i class="fa-solid fa-file-invoice-dollar me-2"></i>Facturación
        </a>
      </li>

      <li>
        <a href="${pageContext.request.contextPath}/reportes" class="nav-link text-dark">
          <i class="fa-solid fa-chart-line me-2"></i>Reportes
        </a>
      </li>

      <!-- 🧑‍💼 Solo visible para Administradores -->
      <c:if test="${sessionScope.usuario != null && sessionScope.usuario.rol == 'Administrador'}">
        <li>
          <a href="${pageContext.request.contextPath}/usuarios" class="nav-link text-dark">
            <i class="fa-solid fa-users me-2"></i>Usuarios
          </a>
        </li>
      </c:if>
    </ul>

    <hr class="my-2 mt-auto">
    <div class="small text-muted">Versión prototipo • 2025</div>
  </aside>

  <!-- MAIN start -->
  <main class="flex-grow-1 main-content p-4">
