package com.famisalud.controller;

import com.famisalud.dao.ReporteDao;
import com.famisalud.model.Reporte;
import com.famisalud.util.Conexion;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import jakarta.servlet.RequestDispatcher;
import java.io.*;
import java.sql.*;
import java.util.List;

@WebServlet(name="ReporteServlet", urlPatterns = {"/reportes"})
public class ReporteServlet extends HttpServlet {

    private void streamCsv(HttpServletResponse resp, String filename, ResultSet rs) throws IOException, SQLException {
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        try (PrintWriter out = resp.getWriter()) {
            ResultSetMetaData md = rs.getMetaData();
            int cols = md.getColumnCount();
            // header
            for (int i = 1; i <= cols; i++) {
                out.print(md.getColumnLabel(i));
                if (i < cols) out.print(",");
            }
            out.println();
            // rows
            while (rs.next()) {
                for (int i = 1; i <= cols; i++) {
                    String val = rs.getString(i);
                    if (val == null) val = "";
                    // escape simple commas & quotes
                    val = val.replace("\"", "\"\"");
                    if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
                        out.print("\"" + val + "\"");
                    } else {
                        out.print(val);
                    }
                    if (i < cols) out.print(",");
                }
                out.println();
            }
            out.flush();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            ReporteDao dao = new ReporteDao(conn);

            switch (action) {
                case "new":
                    req.getRequestDispatcher("/reportes/form.jsp").forward(req, resp);
                    break;

                case "delete":
                    String idDel = req.getParameter("id");
                    if (idDel != null && !idDel.isBlank()) dao.eliminar(Integer.parseInt(idDel));
                    resp.sendRedirect(req.getContextPath() + "/reportes");
                    break;

                case "generate":
                    // generar reporte y enviar CSV
                    String tipo = req.getParameter("tipo"); // si se llama directo
                    String idRep = req.getParameter("id");
                    String filename = "reporte.csv";

                    PreparedStatement ps = null;
                    ResultSet rs = null;
                    if (idRep != null && !idRep.isBlank()) {
                        Reporte r = dao.obtenerPorId(Integer.parseInt(idRep));
                        if (r == null) {
                            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Plantilla de reporte no encontrada");
                            return;
                        }
                        tipo = r.getTipo();
                        // parametros podrían usarse para filtros (no implementados aquí)
                    }

                    if (tipo == null) {
                        resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tipo de reporte requerido");
                        return;
                    }

                    // queries predefinidos seguros
                    String sql;
                    switch (tipo) {
                        case "Pacientes":
                            sql = "SELECT id_paciente, dni, nombre, apellido, fecha_nacimiento, telefono, direccion, correo, fecha_registro FROM paciente ORDER BY fecha_registro DESC";
                            ps = conn.prepareStatement(sql);
                            break;
                        case "Citas":
                            sql = "SELECT c.id_cita, CONCAT(p.nombre,' ',p.apellido) AS paciente, CONCAT(m.nombre,' ',m.apellido) AS medico, c.fecha, c.hora, c.motivo, c.estado FROM cita c LEFT JOIN paciente p ON c.id_paciente=p.id_paciente LEFT JOIN medico m ON c.id_medico=m.id_medico ORDER BY c.fecha DESC, c.hora DESC";
                            ps = conn.prepareStatement(sql);
                            break;
                        case "Facturacion":
                        case "Facturación":
                            sql = "SELECT f.id_factura, f.codigo, CONCAT(p.nombre,' ',p.apellido) AS paciente, f.total, f.fecha, f.estado FROM factura f LEFT JOIN paciente p ON f.id_paciente = p.id_paciente ORDER BY f.fecha DESC";
                            ps = conn.prepareStatement(sql);
                            break;
                        case "Medicos":
                            sql = "SELECT m.id_medico, m.dni, m.nombre, m.apellido, e.nombre AS especialidad, m.telefono, m.estado FROM medico m LEFT JOIN especialidad e ON m.id_especialidad = e.id_especialidad ORDER BY m.nombre, m.apellido";
                            ps = conn.prepareStatement(sql);
                            break;
                        default:
                            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Tipo de reporte no soportado o personalizado deshabilitado");
                            return;
                    }

                    rs = ps.executeQuery();
                    // nombre de archivo por tipo
                    filename = "reporte_" + tipo.toLowerCase() + ".csv";
                    streamCsv(resp, filename, rs);
                    break;

                default:
                    List<Reporte> lista = dao.listar();
                    req.setAttribute("reportes", lista);
                    req.getRequestDispatcher("/reportes/list.jsp").forward(req, resp);
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("Error en ReporteServlet", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // crear plantilla de reporte
        req.setCharacterEncoding("UTF-8");
        try (Connection conn = Conexion.getConnection()) {
            ReporteDao dao = new ReporteDao(conn);
            String nombre = req.getParameter("nombre");
            String tipo = req.getParameter("tipo");
            String parametros = req.getParameter("parametros");

            if (nombre == null || nombre.isBlank() || tipo == null || tipo.isBlank()) {
                req.setAttribute("error", "Nombre y tipo son obligatorios");
                req.getRequestDispatcher("/reportes/form.jsp").forward(req, resp);
                return;
            }

            Reporte r = new Reporte();
            r.setNombre(nombre);
            r.setTipo(tipo);
            r.setParametros(parametros);

            // usuario en sesión (opcional)
            HttpSession s = req.getSession(false);
            if (s != null && s.getAttribute("usuario") != null) {
                com.famisalud.model.Usuario u = (com.famisalud.model.Usuario) s.getAttribute("usuario");
                r.setCreadoPor(u.getIdUsuario());
            }

            dao.crear(r);
            resp.sendRedirect(req.getContextPath() + "/reportes");
        } catch (Exception ex) {
            ex.printStackTrace();
            throw new ServletException("Error al guardar plantilla", ex);
        }
    }
}
