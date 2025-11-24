package com.famisalud.controller;

import com.famisalud.dao.FacturaDao;
import com.famisalud.dao.PacienteDao;
import com.famisalud.dao.CitaDao;
import com.famisalud.model.Factura;
import com.famisalud.model.Paciente;
import com.famisalud.model.Cita;
import com.famisalud.util.Conexion;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.util.List;

@WebServlet(name="FacturaServlet", urlPatterns = {"/facturas", "/facturacion"})
public class FacturaServlet extends HttpServlet {

    private void logS(String s) { System.out.println("[FacturaServlet] " + s); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            FacturaDao dao = new FacturaDao(conn);
            PacienteDao pDao = new PacienteDao(conn);
            CitaDao cDao = new CitaDao(conn);

            switch (action) {
                case "new":
                    req.setAttribute("pacientes", pDao.listar());
                    req.setAttribute("citas", cDao.listar());
                    // generar código solo al crear
                    req.setAttribute("codigoAuto", dao.generarCodigoUnico());
                    req.getRequestDispatcher("/facturas/form.jsp").forward(req, resp);
                    break;

                case "edit":
                    String idEditParam = req.getParameter("id");
                    if (idEditParam == null || idEditParam.isBlank()) {
                        resp.sendRedirect(req.getContextPath() + "/facturas");
                        return;
                    }
                    int idEdit = Integer.parseInt(idEditParam);
                    Factura f = dao.obtenerPorId(idEdit);
                    if (f == null) {
                        resp.sendRedirect(req.getContextPath() + "/facturas");
                        return;
                    }
                    req.setAttribute("factura", f);
                    req.setAttribute("pacientes", pDao.listar());
                    req.setAttribute("citas", cDao.listar());
                    req.getRequestDispatcher("/facturas/form.jsp").forward(req, resp);
                    break;

                case "delete":
                    String idDelParam = req.getParameter("id");
                    if (idDelParam != null && !idDelParam.isBlank()) {
                        dao.eliminar(Integer.parseInt(idDelParam));
                    }
                    resp.sendRedirect(req.getContextPath() + "/facturas");
                    break;

                default:
                    List<Factura> lista = dao.listar();
                    req.setAttribute("facturas", lista);
                    req.getRequestDispatcher("/facturas/list.jsp").forward(req, resp);
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("Error en FacturaServlet", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try (Connection conn = Conexion.getConnection()) {
            FacturaDao dao = new FacturaDao(conn);

            String idStr = req.getParameter("id_factura");
            String codigo = req.getParameter("codigo");
            String idPacienteStr = req.getParameter("id_paciente");
            String idCitaStr = req.getParameter("id_cita");
            String totalStr = req.getParameter("total");
            String estado = req.getParameter("estado");

            if (idPacienteStr == null || idPacienteStr.isBlank() || totalStr == null || totalStr.isBlank()) {
                req.setAttribute("error", "Paciente y total son obligatorios");
                RequestDispatcher rd = req.getRequestDispatcher("/facturas/form.jsp");
                rd.forward(req, resp);
                return;
            }

            int idPaciente = Integer.parseInt(idPacienteStr);
            Integer idCita = (idCitaStr == null || idCitaStr.isBlank()) ? null : Integer.valueOf(idCitaStr);
            BigDecimal total = new BigDecimal(totalStr);

            // tomar usuario de sesión si existe
            HttpSession s = req.getSession(false);
            Integer usuarioId = null;
            if (s != null && s.getAttribute("usuario") != null) {
                com.famisalud.model.Usuario u = (com.famisalud.model.Usuario) s.getAttribute("usuario");
                usuarioId = u.getIdUsuario();
            }

            Factura f = new Factura();
            if (idStr != null && !idStr.isBlank()) f.setIdFactura(Integer.parseInt(idStr));
            f.setCodigo(codigo);
            f.setIdPaciente(idPaciente);
            f.setIdCita(idCita);
            f.setTotal(total);
            f.setFecha(new Timestamp(System.currentTimeMillis()));
            f.setEstado(estado == null ? "Pendiente" : estado);
            f.setUsuarioGenero(usuarioId);

            if (idStr == null || idStr.isBlank()) {
                dao.crear(f);
                logS("Factura creada: " + f.getCodigo());
            } else {
                dao.actualizar(f);
                logS("Factura actualizada id=" + f.getIdFactura());
            }

            resp.sendRedirect(req.getContextPath() + "/facturas");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("Error al procesar factura", ex);
        }
    }
}
