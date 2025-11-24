package com.famisalud.dao;

import com.famisalud.model.Reporte;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReporteDao {
    private final Connection conn;

    public ReporteDao(Connection conn) { this.conn = conn; }

    public List<Reporte> listar() throws SQLException {
        List<Reporte> lista = new ArrayList<>();
        String sql = "SELECT id_reporte, nombre, tipo, parametros, creado_por, creado_en FROM reporte ORDER BY creado_en DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Reporte r = mapear(rs);
                lista.add(r);
            }
        }
        return lista;
    }

    public Reporte obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id_reporte, nombre, tipo, parametros, creado_por, creado_en FROM reporte WHERE id_reporte = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public int crear(Reporte r) throws SQLException {
        String sql = "INSERT INTO reporte (nombre, tipo, parametros, creado_por) VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getNombre());
            ps.setString(2, r.getTipo());
            ps.setString(3, r.getParametros());
            if (r.getCreadoPor() == null) ps.setNull(4, Types.INTEGER);
            else ps.setInt(4, r.getCreadoPor());
            int affected = ps.executeUpdate();
            if (affected == 0) throw new SQLException("No se insertó el reporte.");
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        return -1;
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM reporte WHERE id_reporte = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Reporte mapear(ResultSet rs) throws SQLException {
        Reporte r = new Reporte();
        r.setIdReporte(rs.getInt("id_reporte"));
        r.setNombre(rs.getString("nombre"));
        r.setTipo(rs.getString("tipo"));
        r.setParametros(rs.getString("parametros"));
        int cp = rs.getInt("creado_por");
        if (rs.wasNull()) r.setCreadoPor(null); else r.setCreadoPor(cp);
        r.setCreadoEn(rs.getTimestamp("creado_en"));
        return r;
    }
}
