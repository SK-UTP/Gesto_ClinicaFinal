package com.famisalud.controller;

import com.famisalud.dao.HistorialClinicoDao;
import com.famisalud.dao.PacienteDao;
import com.famisalud.dao.MedicoDao;
import com.famisalud.model.HistorialClinico;
import com.famisalud.model.Paciente;
import com.famisalud.model.Medico;
import com.famisalud.util.Conexion;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.util.List;

@WebServlet(name = "HistorialClinicoServlet", urlPatterns = {"/historial"})
public class HistorialClinicoServlet extends HttpServlet {

    private void logS(String s) { System.out.println("[HistorialClinicoServlet] " + s); }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            HistorialClinicoDao dao = new HistorialClinicoDao(conn);
            PacienteDao pDao = new PacienteDao(conn);
            MedicoDao mDao = new MedicoDao(conn);

            switch (action) {
                case "new":
                    req.setAttribute("pacientes", pDao.listar());
                    req.setAttribute("medicos", mDao.listar());
                    req.getRequestDispatcher("/historial/form.jsp").forward(req, resp);
                    break;

                case "edit":
                    String idParam = req.getParameter("id");
                    if (idParam == null || idParam.isBlank()) {
                        resp.sendRedirect(req.getContextPath() + "/historial");
                        return;
                    }
                    int idEdit = Integer.parseInt(idParam);
                    HistorialClinico h = dao.obtenerPorId(idEdit);
                    if (h == null) {
                        resp.sendRedirect(req.getContextPath() + "/historial");
                        return;
                    }
                    req.setAttribute("historial", h);
                    req.setAttribute("pacientes", pDao.listar());
                    req.setAttribute("medicos", mDao.listar());
                    req.getRequestDispatcher("/historial/form.jsp").forward(req, resp);
                    break;

                case "delete":
                    String idDelParam = req.getParameter("id");
                    if (idDelParam != null && !idDelParam.isBlank()) {
                        int idDel = Integer.parseInt(idDelParam);
                        dao.eliminar(idDel);
                    }
                    resp.sendRedirect(req.getContextPath() + "/historial");
                    break;

                default:
                    List<HistorialClinico> lista = dao.listar();
                    req.setAttribute("lista", lista);
                    req.getRequestDispatcher("/historial/list.jsp").forward(req, resp);
                    break;
            }

        } catch (Exception ex) {
            logS("ERROR doGet: " + ex.getMessage());
            ex.printStackTrace();
            throw new ServletException("Error en HistorialClinicoServlet", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        try (Connection conn = Conexion.getConnection()) {
            HistorialClinicoDao dao = new HistorialClinicoDao(conn);

            String idStr = req.getParameter("id_historial");
            String idPacienteStr = req.getParameter("id_paciente");
            String idMedicoStr = req.getParameter("id_medico");
            String diagnostico = req.getParameter("diagnostico");
            String tratamiento = req.getParameter("tratamiento");
            String fechaStr = req.getParameter("fecha");
            String estado = req.getParameter("estado");
            String observaciones = req.getParameter("observaciones");

            HistorialClinico h = new HistorialClinico();
            if (idPacienteStr != null && !idPacienteStr.isBlank()) h.setIdPaciente(Integer.parseInt(idPacienteStr));
            if (idMedicoStr != null && !idMedicoStr.isBlank()) h.setIdMedico(Integer.parseInt(idMedicoStr));
            h.setDiagnostico(diagnostico);
            h.setTratamiento(tratamiento);
            if (fechaStr != null && !fechaStr.isBlank()) h.setFecha(Date.valueOf(fechaStr));
            h.setEstado(estado);
            h.setObservaciones(observaciones);

            if (idStr == null || idStr.isBlank()) {
                dao.crear(h);
                logS("Crear historial pacienteId=" + h.getIdPaciente());
            } else {
                h.setIdHistorial(Integer.parseInt(idStr));
                dao.actualizar(h);
                logS("Actualizar historial id=" + h.getIdHistorial());
            }

            resp.sendRedirect(req.getContextPath() + "/historial");

        } catch (Exception ex) {
            logS("ERROR doPost: " + ex.getMessage());
            ex.printStackTrace();
            throw new ServletException("Error guardando historial", ex);
        }
    }
}
