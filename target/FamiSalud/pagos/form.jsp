<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="../header.jsp" %>

<%
  com.famisalud.model.Factura factura = (com.famisalud.model.Factura) request.getAttribute("factura");
%>

<div class="container mt-3">
  <div class="card shadow-sm">
    <div class="card-body">
      <h5 class="card-title mb-3">Registrar Pago</h5>

      <form action="${pageContext.request.contextPath}/pagos" method="post">
        <div class="mb-3">
          <label class="form-label">Factura</label>
          <input type="number" name="id_factura" class="form-control" required value="${param.id_factura != null ? param.id_factura : (factura != null ? factura.idFactura : '')}" />
        </div>

        <div class="mb-3">
          <label class="form-label">Monto</label>
          <input type="number" step="0.01" name="monto" class="form-control" required />
        </div>

        <div class="mb-3">
          <label class="form-label">Método de pago</label>
          <select name="metodo_pago" class="form-select">
            <option value="Efectivo">Efectivo</option>
            <option value="Tarjeta">Tarjeta</option>
            <option value="Transferencia">Transferencia</option>
            <option value="Otro">Otro</option>
          </select>
        </div>

        <div class="mb-3">
          <label class="form-label">Referencia (opcional)</label>
          <input name="referencia" class="form-control" />
        </div>

        <div class="text-end">
          <button class="btn btn-primary" type="submit">Registrar pago</button>
          <a class="btn btn-secondary" href="${pageContext.request.contextPath}/pagos">Cancelar</a>
        </div>
      </form>
    </div>
  </div>
</div>

<%@ include file="../footer.jsp" %>
