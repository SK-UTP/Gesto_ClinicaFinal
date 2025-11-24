package com.famisalud.controller;

import com.famisalud.dao.UsuarioDao;
import com.famisalud.model.Usuario;
import com.famisalud.util.Conexion;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.util.List;

@WebServlet(name = "UsuarioServlet", urlPatterns = {"/usuarios"})
public class UsuarioServlet extends HttpServlet {

    /**
     * GET: listar (default), new (form vacio), edit (form con datos), delete
     * Uso:
     *  /usuarios?action=list
     *  /usuarios?action=new
     *  /usuarios?action=edit&id=NN
     *  /usuarios?action=delete&id=NN
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Control de sesión: si no hay usuario, redirigir a login
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // Sólo permitir acceso a usuarios si el usuario es Administrador
        Object obj = session.getAttribute("usuario");
        if (obj == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        Usuario sesUser = (Usuario) obj;
        String role = sesUser.getRol();

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) action = "list";

        try (Connection conn = Conexion.getConnection()) {
            UsuarioDao dao = new UsuarioDao(conn);

            switch (action) {
                case "new":
                    // Sólo admins pueden crear (si quieres que recep también lo haga quita la validación)
                    if (!"Administrador".equalsIgnoreCase(role)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado.");
                        return;
                    }
                    request.setAttribute("usuario", new Usuario());
                    request.getRequestDispatcher("/usuarios/form.jsp").forward(request, response);
                    break;

                case "edit":
                    // Sólo admins pueden editar
                    if (!"Administrador".equalsIgnoreCase(role)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado.");
                        return;
                    }
                    String idStr = request.getParameter("id");
                    int id = 0;
                    try { id = Integer.parseInt(idStr); } catch (Exception ex) { id = 0; }
                    if (id <= 0) {
                        response.sendRedirect(request.getContextPath() + "/usuarios");
                        return;
                    }
                    Usuario u = dao.obtenerPorId(id);
                    request.setAttribute("usuario", u != null ? u : new Usuario());
                    request.getRequestDispatcher("/usuarios/form.jsp").forward(request, response);
                    break;

                case "delete":
                    // Sólo admins pueden eliminar
                    if (!"Administrador".equalsIgnoreCase(role)) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado.");
                        return;
                    }
                    String idDel = request.getParameter("id");
                    try {
                        int idD = Integer.parseInt(idDel);
                        dao.eliminar(idD);
                    } catch (Exception ignored) {}
                    response.sendRedirect(request.getContextPath() + "/usuarios");
                    break;

                case "list":
                default:
                    // Listado visible para todos los roles (si quieres restringir, valida role arriba)
                    List<Usuario> lista = dao.listar();
                    request.setAttribute("usuarios", lista);
                    RequestDispatcher rd = request.getRequestDispatcher("/usuarios/list.jsp");
                    rd.forward(request, response);
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error interno al procesar usuarios: " + e.getMessage());
            request.getRequestDispatcher("/error.jsp").forward(request, response);
        }
    }

    /**
     * POST: crear o actualizar. Sólo Administrador.
     * El formulario envía id_usuario (si edición) y los campos.
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Usuario sesUser = (Usuario) session.getAttribute("usuario");
        if (!"Administrador".equalsIgnoreCase(sesUser.getRol())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado.");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String idStr = request.getParameter("id_usuario");
        int id = 0;
        try { id = Integer.parseInt(idStr); } catch (Exception ex) { id = 0; }

        String username = request.getParameter("username");
        String password = request.getParameter("password"); // puede venir vacío para conservar
        String rol = request.getParameter("rol");
        String nombre = request.getParameter("nombre_completo");
        String email = request.getParameter("email");

        try (Connection conn = Conexion.getConnection()) {
            UsuarioDao dao = new UsuarioDao(conn);

            Usuario u = new Usuario();
            u.setIdUsuario(id);
            u.setUsername(username);

            if (id > 0 && (password == null || password.isBlank())) {
                // conservar la contraseña actual
                Usuario existente = dao.obtenerPorId(id);
                u.setPassword(existente != null ? existente.getPassword() : "");
            } else {
                u.setPassword(password != null ? password : "");
            }

            u.setRol(rol);
            u.setNombreCompleto(nombre);
            u.setEmail(email);

            if (id == 0) {
                dao.crear(u);
            } else {
                dao.actualizar(u);
            }

            response.sendRedirect(request.getContextPath() + "/usuarios");

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Error al guardar usuario: " + e.getMessage());
            request.setAttribute("usuario", new Usuario()); // para evitar NPE en JSP
            request.getRequestDispatcher("/usuarios/form.jsp").forward(request, response);
        }
    }
}
