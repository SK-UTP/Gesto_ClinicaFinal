package com.famisalud.controller;

import com.famisalud.dao.PagoDao;
import com.famisalud.dao.FacturaDao;
import com.famisalud.model.Pago;
import com.famisalud.model.Factura;
import com.famisalud.util.Conexion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.RequestDispatcher;
import java.io.IOException;
import java.sql.Connection;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@WebServlet(name="PagoServlet", urlPatterns = {"/pagos"})
public class PagoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, jakarta.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            PagoDao dao = new PagoDao(conn);
            FacturaDao fDao = new FacturaDao(conn);

            switch (action) {
                case "new":
                    String idFact = req.getParameter("id_factura");
                    if (idFact != null && !idFact.isBlank()) {
                        Factura f = fDao.obtenerPorId(Integer.parseInt(idFact));
                        req.setAttribute("factura", f);
                    }
                    req.getRequestDispatcher("/pagos/form.jsp").forward(req, resp);
                    break;

                case "byFactura":
                    String idF = req.getParameter("id_factura");
                    if (idF != null && !idF.isBlank()) {
                        List<Pago> lista = dao.listarPorFactura(Integer.parseInt(idF));
                        req.setAttribute("pagos", lista);
                        req.getRequestDispatcher("/pagos/list_by_factura.jsp").forward(req, resp);
                    } else {
                        resp.sendRedirect(req.getContextPath() + "/pagos");
                    }
                    break;

                case "delete":
                    String idDel = req.getParameter("id");
                    if (idDel != null && !idDel.isBlank()) dao.eliminar(Integer.parseInt(idDel));
                    resp.sendRedirect(req.getContextPath() + "/pagos");
                    break;

                default:
                    List<Pago> all = dao.listar();
                    req.setAttribute("pagos", all);
                    req.getRequestDispatcher("/pagos/list.jsp").forward(req, resp);
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("Error en PagoServlet", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, jakarta.servlet.http.HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try (Connection conn = Conexion.getConnection()) {
            PagoDao dao = new PagoDao(conn);

            String idFacturaStr = req.getParameter("id_factura");
            String montoStr = req.getParameter("monto");
            String metodo = req.getParameter("metodo_pago");
            String referencia = req.getParameter("referencia");

            int idFactura = Integer.parseInt(idFacturaStr);
            BigDecimal monto = new BigDecimal(montoStr);

            Pago p = new Pago();
            p.setIdFactura(idFactura);
            p.setMonto(monto);
            p.setMetodoPago(metodo);
            p.setReferencia(referencia);
            p.setFecha(new Timestamp(System.currentTimeMillis()));

            dao.crear(p); // crea pago y actualiza factura si aplica

            resp.sendRedirect(req.getContextPath() + "/pagos?action=byFactura&id_factura=" + idFactura);
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("Error procesando pago", ex);
        }
    }
}
