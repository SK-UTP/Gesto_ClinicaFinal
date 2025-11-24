package com.famisalud.controller;

import com.famisalud.dao.PacienteDao;
import com.famisalud.model.Paciente;
import com.famisalud.util.Conexion;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;

@WebServlet(name = "PacienteServlet", urlPatterns = {"/pacientes"})
public class PacienteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            PacienteDao dao = new PacienteDao(conn);

            switch (action) {
                case "new":
                    request.getRequestDispatcher("/pacientes/form.jsp").forward(request, response);
                    break;

                case "edit":
                    int id = Integer.parseInt(request.getParameter("id"));
                    Paciente pac = dao.obtenerPorId(id);
                    request.setAttribute("paciente", pac);
                    request.getRequestDispatcher("/pacientes/form.jsp").forward(request, response);
                    break;

                case "delete":
                    int idDel = Integer.parseInt(request.getParameter("id"));
                    dao.eliminar(idDel);
                    response.sendRedirect(request.getContextPath() + "/pacientes");
                    break;

                default:
                    List<Paciente> lista = dao.listar();
                    request.setAttribute("listaPacientes", lista);
                    request.getRequestDispatcher("/pacientes/list.jsp").forward(request, response);
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        String dni = request.getParameter("dni");
        String nombre = request.getParameter("nombre");
        String apellido = request.getParameter("apellido");
        String telefono = request.getParameter("telefono");
        String direccion = request.getParameter("direccion");
        String correo = request.getParameter("correo");

        try (Connection conn = Conexion.getConnection()) {
            PacienteDao dao = new PacienteDao(conn);
            Paciente p = new Paciente();

            p.setDni(dni);
            p.setNombre(nombre);
            p.setApellido(apellido);
            p.setTelefono(telefono);
            p.setDireccion(direccion);
            p.setCorreo(correo);

            if (idStr == null || idStr.isBlank()) {
                dao.crear(p);
            } else {
                p.setIdPaciente(Integer.parseInt(idStr));
                dao.actualizar(p);
            }

            response.sendRedirect(request.getContextPath() + "/pacientes");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }
}
