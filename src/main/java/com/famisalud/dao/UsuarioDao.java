package com.famisalud.dao;

import com.famisalud.model.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDao {
    private final Connection conn;

    public UsuarioDao(Connection conn) {
        this.conn = conn;
    }

    
    public Usuario validar(String username, String password) throws SQLException {
        System.out.println("DEBUG UsuarioDAO.validar -> username=" + username + " password=" + password);
        String sql = "SELECT id_usuario, username, password, rol, nombre_completo, email " +
                     "FROM usuario WHERE username = ? AND password = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("id_usuario"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRol(rs.getString("rol"));
                    u.setNombreCompleto(rs.getString("nombre_completo"));
                    u.setEmail(rs.getString("email"));
                    System.out.println("DEBUG UsuarioDAO.validar -> encontrado id=" + u.getIdUsuario());
                    return u;
                }
            }
        }
        System.out.println("DEBUG UsuarioDAO.validar -> no encontrado");
        return null;
    }

    
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id_usuario, username, password, rol, nombre_completo, email FROM usuario ORDER BY id_usuario";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearUsuario(rs));
            }
        }
        return lista;
    }

   
    public Usuario obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id_usuario, username, password, rol, nombre_completo, email FROM usuario WHERE id_usuario = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearUsuario(rs);
            }
        }
        return null;
    }

    
    public int crear(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario (username, password, rol, nombre_completo, email) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword()); // si usas hash, pasa el hash aquí
            ps.setString(3, u.getRol());
            ps.setString(4, u.getNombreCompleto());
            ps.setString(5, u.getEmail());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Crear usuario falló, no se insertó fila.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    
    public boolean actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE usuario SET username=?, password=?, rol=?, nombre_completo=?, email=? WHERE id_usuario=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol());
            ps.setString(4, u.getNombreCompleto());
            ps.setString(5, u.getEmail());
            ps.setInt(6, u.getIdUsuario());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

   
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM usuario WHERE id_usuario = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    
    public boolean existePorUsername(String username, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario WHERE username = ?";
        if (excludeId != null) {
            sql += " AND id_usuario <> ?";
        }
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            if (excludeId != null) ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

   
    private Usuario mapearUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRol(rs.getString("rol"));
        u.setNombreCompleto(rs.getString("nombre_completo"));
        u.setEmail(rs.getString("email"));
        return u;
    }
}
