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

@WebServlet(name = "LoginServlet", urlPatterns = {"/LoginServlet"})
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("usuario");
        String password = request.getParameter("clave");

        // Validaciones básicas
        if (username == null) username = "";
        if (password == null) password = "";

        if (username.isBlank() || password.isBlank()) {
            request.setAttribute("error", "Debe ingresar usuario y contraseña");
            RequestDispatcher rd = request.getRequestDispatcher("login.jsp");
            rd.forward(request, response);
            return;
        }

        // Intentar validar en BD
        try (Connection conn = Conexion.getConnection()) {
            UsuarioDao dao = new UsuarioDao(conn);
            Usuario u = dao.validar(username, password); // debe devolver null si no coincide

            if (u != null) {
                HttpSession session = request.getSession(true);
                session.setAttribute("usuario", u);

                // REDIRIGIMOS al servlet /dashboard (no a la JSP directa)
                response.sendRedirect(request.getContextPath() + "/dashboard");
            } else {
                request.setAttribute("error", "Usuario o contraseña incorrectos");
                RequestDispatcher rd = request.getRequestDispatcher("login.jsp");
                rd.forward(request, response);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            request.setAttribute("error", "Error interno (BD). Revise logs.");
            RequestDispatcher rd = request.getRequestDispatcher("login.jsp");
            rd.forward(request, response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession s = request.getSession(false);
        if (s != null && s.getAttribute("usuario") != null) {
            // REDIRIGIMOS al servlet /dashboard
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            RequestDispatcher rd = request.getRequestDispatcher("login.jsp");
            rd.forward(request, response);
        }
    }
}
