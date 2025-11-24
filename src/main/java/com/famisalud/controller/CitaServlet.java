package com.famisalud.controller;

import com.famisalud.dao.CitaDao;
import com.famisalud.dao.MedicoDao;
import com.famisalud.dao.PacienteDao;
import com.famisalud.model.Cita;
import com.famisalud.model.Medico;
import com.famisalud.model.Paciente;
import com.famisalud.util.Conexion;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.Time;
import java.util.List;

@WebServlet(name = "CitaServlet", urlPatterns = {"/citas"})
public class CitaServlet extends HttpServlet {

    private void logS(String s) { System.out.println("[CitaServlet] " + s); }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            CitaDao dao = new CitaDao(conn);
            PacienteDao pDao = new PacienteDao(conn);
            MedicoDao mDao = new MedicoDao(conn);

            switch (action) {
                case "new":
                    request.setAttribute("pacientes", pDao.listar());
                    request.setAttribute("medicos", mDao.listar());
                    request.getRequestDispatcher("/citas/form.jsp").forward(request, response);
                    break;
                case "edit":
                    String idParam = request.getParameter("id");
                    logS("GET edit id param = " + idParam);
                    int idEdit = Integer.parseInt(idParam);
                    Cita c = dao.obtenerPorId(idEdit);
                    request.setAttribute("cita", c);
                    request.setAttribute("pacientes", pDao.listar());
                    request.setAttribute("medicos", mDao.listar());
                    request.getRequestDispatcher("/citas/form.jsp").forward(request, response);
                    break;
                case "delete":
                    int idDel = Integer.parseInt(request.getParameter("id"));
                    dao.eliminar(idDel);
                    response.sendRedirect(request.getContextPath() + "/citas");
                    break;
                default:
                    List<Cita> lista = dao.listar();
                    request.setAttribute("citas", lista);
                    request.getRequestDispatcher("/citas/list.jsp").forward(request, response);
                    break;
            }
        } catch (Exception e) {
            logS("ERROR doGet: " + e.getMessage());
            throw new ServletException("Error al procesar citas", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        try (Connection conn = Conexion.getConnection()) {
            CitaDao dao = new CitaDao(conn);

            String idStr = request.getParameter("id_cita");
            logS("POST recibidos: id_cita=" + idStr
                 + ", id_paciente=" + request.getParameter("id_paciente")
                 + ", id_medico=" + request.getParameter("id_medico")
                 + ", fecha=" + request.getParameter("fecha")
                 + ", hora=" + request.getParameter("hora"));

            Integer id = (idStr == null || idStr.isBlank()) ? null : Integer.valueOf(idStr);
            int idPaciente = Integer.parseInt(request.getParameter("id_paciente"));
            int idMedico = Integer.parseInt(request.getParameter("id_medico"));
            String fechaStr = request.getParameter("fecha");
            String horaStr = request.getParameter("hora");
            String motivo = request.getParameter("motivo");
            String estado = request.getParameter("estado");

            Date fecha = Date.valueOf(fechaStr);
            Time hora = Time.valueOf(horaStr + ":00");

            if (dao.existeConflicto(idMedico, fecha, hora, id)) {
                request.setAttribute("error", "Ya existe una cita para este médico en la fecha y hora seleccionadas.");
                request.setAttribute("pacientes", new PacienteDao(conn).listar());
                request.setAttribute("medicos", new MedicoDao(conn).listar());
                Cita ctmp = new Cita();
                if (id != null) ctmp.setIdCita(id);
                ctmp.setIdPaciente(idPaciente);
                ctmp.setIdMedico(idMedico);
                ctmp.setFecha(fecha);
                ctmp.setHora(hora);
                ctmp.setMotivo(motivo);
                ctmp.setEstado(estado);
                request.setAttribute("cita", ctmp);
                RequestDispatcher rd = request.getRequestDispatcher("/citas/form.jsp");
                rd.forward(request, response);
                return;
            }

            Cita c = new Cita();
            if (id != null) c.setIdCita(id);
            c.setIdPaciente(idPaciente);
            c.setIdMedico(idMedico);
            c.setFecha(fecha);
            c.setHora(hora);
            c.setMotivo(motivo);
            c.setEstado(estado == null ? "Pendiente" : estado);

            boolean ok;
            if (id == null) {
                int newId = dao.crear(c);
                logS("Crear cita -> newId=" + newId);
                ok = newId > 0;
            } else {
                ok = dao.actualizar(c);
                logS("Actualizar cita id=" + id + " -> ok=" + ok);
            }

            if (!ok) throw new ServletException("No se pudo guardar la cita (operación devolvió false).");

            response.sendRedirect(request.getContextPath() + "/citas");
        } catch (Exception e) {
            logS("ERROR doPost: " + e.getMessage());
            throw new ServletException("Error al guardar cita", e);
        }
    }
}
