package com.famisalud.dao;

import com.famisalud.model.Factura;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class FacturaDao {
    private final Connection conn;

    public FacturaDao(Connection conn) { this.conn = conn; }

    public List<Factura> listar() throws SQLException {
        List<Factura> lista = new ArrayList<>();
        String sql = """
            SELECT f.id_factura, f.codigo, f.id_paciente, f.id_cita, f.total, f.fecha, f.estado, f.usuario_genero,
                   CONCAT(p.nombre,' ',p.apellido) AS paciente_nombre,
                   CONCAT('Cita #', c.id_cita, ' - ', c.fecha) AS cita_info,
                   u.username AS usuario_nombre
            FROM factura f
            LEFT JOIN paciente p ON f.id_paciente = p.id_paciente
            LEFT JOIN cita c ON f.id_cita = c.id_cita
            LEFT JOIN usuario u ON f.usuario_genero = u.id_usuario
            ORDER BY f.fecha DESC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Factura obtenerPorId(int id) throws SQLException {
        String sql = """
            SELECT f.id_factura, f.codigo, f.id_paciente, f.id_cita, f.total, f.fecha, f.estado, f.usuario_genero,
                   CONCAT(p.nombre,' ',p.apellido) AS paciente_nombre,
                   CONCAT('Cita #', c.id_cita, ' - ', c.fecha) AS cita_info,
                   u.username AS usuario_nombre
            FROM factura f
            LEFT JOIN paciente p ON f.id_paciente = p.id_paciente
            LEFT JOIN cita c ON f.id_cita = c.id_cita
            LEFT JOIN usuario u ON f.usuario_genero = u.id_usuario
            WHERE f.id_factura = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public int crear(Factura f) throws SQLException {
        String sql = "INSERT INTO factura (codigo, id_paciente, id_cita, total, fecha, estado, usuario_genero) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getCodigo());
            ps.setInt(2, f.getIdPaciente());
            if (f.getIdCita() == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, f.getIdCita());
            ps.setBigDecimal(4, f.getTotal());
            ps.setTimestamp(5, f.getFecha());
            ps.setString(6, f.getEstado() == null ? "Pendiente" : f.getEstado());
            if (f.getUsuarioGenero() == null) ps.setNull(7, Types.INTEGER);
            else ps.setInt(7, f.getUsuarioGenero());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("Crear factura falló, no se insertó fila.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean actualizar(Factura f) throws SQLException {
        String sql = "UPDATE factura SET codigo=?, id_paciente=?, id_cita=?, total=?, fecha=?, estado=?, usuario_genero=? WHERE id_factura=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getCodigo());
            ps.setInt(2, f.getIdPaciente());
            if (f.getIdCita() == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, f.getIdCita());
            ps.setBigDecimal(4, f.getTotal());
            ps.setTimestamp(5, f.getFecha());
            ps.setString(6, f.getEstado());
            if (f.getUsuarioGenero() == null) ps.setNull(7, Types.INTEGER);
            else ps.setInt(7, f.getUsuarioGenero());
            ps.setInt(8, f.getIdFactura());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM factura WHERE id_factura = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Generador simple de código: FAC-YYYYMMDD-HHMMSS-XXXX
    public String generarCodigoUnico() {
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
        String time = java.time.LocalDateTime.now().format(fmt);
        int rand = (int)(Math.random() * 9000) + 1000;
        return "FAC-" + time + "-" + rand;
    }

    private Factura mapear(ResultSet rs) throws SQLException {
        Factura f = new Factura();
        f.setIdFactura(rs.getInt("id_factura"));
        f.setCodigo(rs.getString("codigo"));
        f.setIdPaciente(rs.getInt("id_paciente"));
        int idC = rs.getInt("id_cita");
        if (rs.wasNull()) f.setIdCita(null); else f.setIdCita(idC);
        f.setTotal(rs.getBigDecimal("total"));
        f.setFecha(rs.getTimestamp("fecha"));
        f.setEstado(rs.getString("estado"));
        int ug = rs.getInt("usuario_genero");
        if (rs.wasNull()) f.setUsuarioGenero(null); else f.setUsuarioGenero(ug);
        f.setPacienteNombre(rs.getString("paciente_nombre"));
        f.setCitaInfo(rs.getString("cita_info"));
        f.setUsuarioNombre(rs.getString("usuario_nombre"));
        return f;
    }
}
