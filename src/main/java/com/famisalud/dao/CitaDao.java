package com.famisalud.dao;

import com.famisalud.model.Cita;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CitaDao {
    private final Connection conn;

    public CitaDao(Connection conn) {
        this.conn = conn;
    }

   
    public List<Cita> listar() throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = "SELECT c.id_cita, c.id_paciente, c.id_medico, c.fecha, c.hora, c.motivo, c.estado, " +
                     "p.nombre AS paciente_nombre, m.nombre AS medico_nombre, m.apellido AS medico_apellido " +
                     "FROM cita c " +
                     "LEFT JOIN paciente p ON c.id_paciente = p.id_paciente " +
                     "LEFT JOIN medico m ON c.id_medico = m.id_medico " +
                     "ORDER BY c.fecha DESC, c.hora DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cita c = mapear(rs);
                
                String medFull = safeGetString(rs, "medico_nombre");
                String medApe = safeGetString(rs, "medico_apellido");
                if (medFull != null) c.setMedicoNombre(medFull + (medApe != null ? " " + medApe : ""));
                lista.add(c);
            }
        }
        return lista;
    }

  
    public Cita obtenerPorId(int id) throws SQLException {
        String sql = "SELECT c.id_cita, c.id_paciente, c.id_medico, c.fecha, c.hora, c.motivo, c.estado, " +
                     "p.nombre AS paciente_nombre, p.apellido AS paciente_apellido, " +
                     "m.nombre AS medico_nombre, m.apellido AS medico_apellido " +
                     "FROM cita c " +
                     "LEFT JOIN paciente p ON c.id_paciente = p.id_paciente " +
                     "LEFT JOIN medico m ON c.id_medico = m.id_medico " +
                     "WHERE c.id_cita = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cita c = mapear(rs);
                    // Si tienes apellido de paciente también, construir nombre completo
                    String pacNombre = safeGetString(rs, "paciente_nombre");
                    String pacApe = safeGetString(rs, "paciente_apellido");
                    if (pacNombre != null) c.setPacienteNombre(pacNombre + (pacApe != null ? " " + pacApe : ""));
                    // También medico ya se arma en mapear/listar si aplica
                    String medFull = safeGetString(rs, "medico_nombre");
                    String medApe = safeGetString(rs, "medico_apellido");
                    if (medFull != null) c.setMedicoNombre(medFull + (medApe != null ? " " + medApe : ""));
                    return c;
                }
            }
        }
        return null;
    }

    public int crear(Cita c) throws SQLException {
        String sql = "INSERT INTO cita (id_paciente, id_medico, fecha, hora, motivo, estado) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getIdPaciente());
            ps.setInt(2, c.getIdMedico());
            ps.setDate(3, c.getFecha());
            ps.setTime(4, c.getHora());
            ps.setString(5, c.getMotivo());
            ps.setString(6, c.getEstado() == null ? "Pendiente" : c.getEstado());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Crear cita falló, no se insertó fila.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean actualizar(Cita c) throws SQLException {
        String sql = "UPDATE cita SET id_paciente=?, id_medico=?, fecha=?, hora=?, motivo=?, estado=? WHERE id_cita=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdPaciente());
            ps.setInt(2, c.getIdMedico());
            ps.setDate(3, c.getFecha());
            ps.setTime(4, c.getHora());
            ps.setString(5, c.getMotivo());
            ps.setString(6, c.getEstado());
            ps.setInt(7, c.getIdCita());
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM cita WHERE id_cita = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            return filas > 0;
        }
    }

    // Comprueba si ya existe una cita para el mismo medico, fecha y hora (excluyendo id si edicion)
    public boolean existeConflicto(int idMedico, Date fecha, Time hora, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM cita WHERE id_medico = ? AND fecha = ? AND hora = ?";
        if (excludeId != null) sql += " AND id_cita <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMedico);
            ps.setDate(2, fecha);
            ps.setTime(3, hora);
            if (excludeId != null) ps.setInt(4, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    private Cita mapear(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setIdCita(safeGetInt(rs, "id_cita"));
        c.setIdPaciente(safeGetInt(rs, "id_paciente"));
        c.setIdMedico(safeGetInt(rs, "id_medico"));
        // fecha/hora
        java.sql.Date fechaSql = safeGetDate(rs, "fecha");
        if (fechaSql != null) c.setFecha(fechaSql);
        java.sql.Time horaSql = safeGetTime(rs, "hora");
        if (horaSql != null) c.setHora(horaSql);

        c.setMotivo(safeGetString(rs, "motivo"));
        c.setEstado(safeGetString(rs, "estado"));

        // pacienteNombre y medicoNombre pueden no estar en todos los SELECTs; usamos safeGetString
        String pacienteNombre = safeGetString(rs, "paciente_nombre");
        if (pacienteNombre != null) c.setPacienteNombre(pacienteNombre);

        String medicoNombre = safeGetString(rs, "medico_nombre");
        String medicoApe = safeGetString(rs, "medico_apellido");
        if (medicoNombre != null) c.setMedicoNombre(medicoNombre + (medicoApe != null ? " " + medicoApe : ""));

        return c;
    }

 
    private String safeGetString(ResultSet rs, String col) {
        try {
            return rs.getString(col);
        } catch (SQLException e) {
            return null;
        }
    }

    private Integer safeGetIntObj(ResultSet rs, String col) {
        try {
            int v = rs.getInt(col);
            return rs.wasNull() ? null : v;
        } catch (SQLException e) {
            return null;
        }
    }

    private int safeGetInt(ResultSet rs, String col) {
        try {
            return rs.getInt(col);
        } catch (SQLException e) {
            return 0;
        }
    }

    private Date safeGetDate(ResultSet rs, String col) {
        try {
            return rs.getDate(col);
        } catch (SQLException e) {
            return null;
        }
    }

    private Time safeGetTime(ResultSet rs, String col) {
        try {
            return rs.getTime(col);
        } catch (SQLException e) {
            return null;
        }
    }
}
