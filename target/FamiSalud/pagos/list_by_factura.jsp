<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ include file="../header.jsp" %>

<div class="container mt-3">
  <h4>Pagos de la factura ${param.id_factura}</h4>
  <a class="btn btn-sm btn-success mb-2" href="${pageContext.request.contextPath}/pagos?action=new&id_factura=${param.id_factura}">Registrar pago</a>

  <table class="table table-striped">
    <thead><tr><th>#</th><th>Monto</th><th>Fecha</th><th>Método</th><th>Referencia</th></tr></thead>
    <tbody>
      <c:forEach var="p" items="${pagos}">
        <tr>
          <td>${p.idPago}</td>
          <td>${p.monto}</td>
          <td>${p.fecha}</td>
          <td>${p.metodoPago}</td>
          <td>${p.referencia}</td>
        </tr>
      </c:forEach>
    </tbody>
  </table>
</div>

<%@ include file="../footer.jsp" %>
