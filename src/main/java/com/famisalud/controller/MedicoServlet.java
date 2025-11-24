package com.famisalud.controller;

import com.famisalud.dao.MedicoDao;
import com.famisalud.model.Medico;
import com.famisalud.util.Conexion;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;

@WebServlet(name="MedicoServlet", urlPatterns={"/medicos"})
public class MedicoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            MedicoDao dao = new MedicoDao(conn);

            switch (action) {
                case "new" -> request.getRequestDispatcher("/medicos/form.jsp").forward(request, response);
                case "edit" -> {
                    int id = Integer.parseInt(request.getParameter("id"));
                    Medico m = dao.obtener(id);
                    request.setAttribute("medico", m);
                    request.getRequestDispatcher("/medicos/form.jsp").forward(request, response);
                }
                case "delete" -> {
                    int id = Integer.parseInt(request.getParameter("id"));
                    dao.eliminar(id);
                    response.sendRedirect("medicos");
                }
                default -> {
                    List<Medico> lista = dao.listar();
                    request.setAttribute("lista", lista);
                    request.getRequestDispatcher("/medicos/list.jsp").forward(request, response);
                }
            }

        } catch (Exception e) {
            throw new ServletException("Error al procesar médicos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try (Connection conn = Conexion.getConnection()) {
            MedicoDao dao = new MedicoDao(conn);

            Medico m = new Medico();
            m.setDni(request.getParameter("dni"));
            m.setNombre(request.getParameter("nombre"));
            m.setApellido(request.getParameter("apellido"));
            m.setTelefono(request.getParameter("telefono"));
            m.setEstado(request.getParameter("estado"));
            String idStr = request.getParameter("id_medico");

            boolean exito;
            if (idStr == null || idStr.isBlank()) {
                exito = dao.crear(m);
            } else {
                m.setIdMedico(Integer.parseInt(idStr));
                exito = dao.actualizar(m);
            }

            response.sendRedirect("medicos");
        } catch (Exception e) {
            throw new ServletException("Error al guardar médico", e);
        }
    }
}
