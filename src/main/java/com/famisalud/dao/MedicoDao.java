package com.famisalud.dao;

import com.famisalud.model.Medico;
import java.sql.*;
import java.util.*;

public class MedicoDao {
    private final Connection conn;

    public MedicoDao(Connection conn) {
        this.conn = conn;
    }

    public List<Medico> listar() throws SQLException {
        List<Medico> lista = new ArrayList<>();
        String sql = "SELECT * FROM medico ORDER BY id_medico DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Medico obtener(int id) throws SQLException {
        String sql = "SELECT * FROM medico WHERE id_medico=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public boolean crear(Medico m) throws SQLException {
        String sql = "INSERT INTO medico (dni,nombre,apellido,telefono,estado,id_especialidad,id_usuario) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getDni());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getApellido());
            ps.setString(4, m.getTelefono());
            ps.setString(5, m.getEstado());
            ps.setObject(6, m.getIdEspecialidad());
            ps.setObject(7, m.getIdUsuario());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Medico m) throws SQLException {
        String sql = "UPDATE medico SET dni=?, nombre=?, apellido=?, telefono=?, estado=?, id_especialidad=?, id_usuario=? WHERE id_medico=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getDni());
            ps.setString(2, m.getNombre());
            ps.setString(3, m.getApellido());
            ps.setString(4, m.getTelefono());
            ps.setString(5, m.getEstado());
            ps.setObject(6, m.getIdEspecialidad());
            ps.setObject(7, m.getIdUsuario());
            ps.setInt(8, m.getIdMedico());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM medico WHERE id_medico=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Medico mapear(ResultSet rs) throws SQLException {
        Medico m = new Medico();
        m.setIdMedico(rs.getInt("id_medico"));
        m.setDni(rs.getString("dni"));
        m.setNombre(rs.getString("nombre"));
        m.setApellido(rs.getString("apellido"));
        m.setTelefono(rs.getString("telefono"));
        m.setEstado(rs.getString("estado"));
        m.setIdEspecialidad((Integer) rs.getObject("id_especialidad"));
        m.setIdUsuario((Integer) rs.getObject("id_usuario"));
        return m;
    }
}
