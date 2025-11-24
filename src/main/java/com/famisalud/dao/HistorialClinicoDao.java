package com.famisalud.dao;

import com.famisalud.model.HistorialClinico;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HistorialClinicoDao {
    private final Connection conn;

    public HistorialClinicoDao(Connection conn) {
        this.conn = conn;
    }

    public List<HistorialClinico> listar() throws SQLException {
        List<HistorialClinico> lista = new ArrayList<>();
        String sql = """
            SELECT h.id_historial, h.id_paciente, h.id_medico, h.diagnostico, h.tratamiento, h.fecha, h.estado, h.observaciones,
                   CONCAT(p.nombre,' ',p.apellido) AS paciente_nombre,
                   CONCAT(m.nombre,' ',m.apellido) AS medico_nombre
            FROM historial_clinico h
            LEFT JOIN paciente p ON h.id_paciente = p.id_paciente
            LEFT JOIN medico m ON h.id_medico = m.id_medico
            ORDER BY h.fecha DESC, h.id_historial DESC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HistorialClinico h = mapear(rs);
                lista.add(h);
            }
        }
        return lista;
    }

    public HistorialClinico obtenerPorId(int id) throws SQLException {
        String sql = """
            SELECT h.id_historial, h.id_paciente, h.id_medico, h.diagnostico, h.tratamiento, h.fecha, h.estado, h.observaciones,
                   CONCAT(p.nombre,' ',p.apellido) AS paciente_nombre,
                   CONCAT(m.nombre,' ',m.apellido) AS medico_nombre
            FROM historial_clinico h
            LEFT JOIN paciente p ON h.id_paciente = p.id_paciente
            LEFT JOIN medico m ON h.id_medico = m.id_medico
            WHERE h.id_historial = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public int crear(HistorialClinico h) throws SQLException {
        String sql = "INSERT INTO historial_clinico (id_paciente, id_medico, diagnostico, tratamiento, fecha, estado, observaciones) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getIdPaciente());
            ps.setInt(2, h.getIdMedico());
            ps.setString(3, h.getDiagnostico());
            ps.setString(4, h.getTratamiento());
            ps.setDate(5, h.getFecha());
            ps.setString(6, h.getEstado());
            ps.setString(7, h.getObservaciones());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Crear historial falló, no se insertó fila.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean actualizar(HistorialClinico h) throws SQLException {
        String sql = "UPDATE historial_clinico SET id_paciente=?, id_medico=?, diagnostico=?, tratamiento=?, fecha=?, estado=?, observaciones=? WHERE id_historial=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, h.getIdPaciente());
            ps.setInt(2, h.getIdMedico());
            ps.setString(3, h.getDiagnostico());
            ps.setString(4, h.getTratamiento());
            ps.setDate(5, h.getFecha());
            ps.setString(6, h.getEstado());
            ps.setString(7, h.getObservaciones());
            ps.setInt(8, h.getIdHistorial());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM historial_clinico WHERE id_historial = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private HistorialClinico mapear(ResultSet rs) throws SQLException {
        HistorialClinico h = new HistorialClinico();
        h.setIdHistorial(rs.getInt("id_historial"));
        h.setIdPaciente(rs.getInt("id_paciente"));
        h.setIdMedico(rs.getInt("id_medico"));
        h.setDiagnostico(rs.getString("diagnostico"));
        h.setTratamiento(rs.getString("tratamiento"));
        h.setFecha(rs.getDate("fecha"));
        h.setEstado(rs.getString("estado"));
        h.setObservaciones(rs.getString("observaciones"));
        // notas: paciente/medico nombres disponibles en JSP si se necesita (request attribute)
        return h;
    }
}
