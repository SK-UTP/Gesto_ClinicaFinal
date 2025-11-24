package com.famisalud.dao;

import com.famisalud.model.Pago;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;


public class PagoDao {
    private final Connection conn;

    public PagoDao(Connection conn) {
        this.conn = conn;
    }

  
    public List<Pago> listar() throws SQLException {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id_pago, id_factura, monto, fecha, metodo_pago, referencia FROM pago ORDER BY fecha DESC, id_pago DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    
    public List<Pago> listarPorFactura(int idFactura) throws SQLException {
        List<Pago> lista = new ArrayList<>();
        String sql = "SELECT id_pago, id_factura, monto, fecha, metodo_pago, referencia FROM pago WHERE id_factura = ? ORDER BY fecha DESC, id_pago DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFactura);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

  
    public Pago obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id_pago, id_factura, monto, fecha, metodo_pago, referencia FROM pago WHERE id_pago = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

 
    public int crear(Pago p) throws SQLException {
        String insert = "INSERT INTO pago (id_factura, monto, fecha, metodo_pago, referencia) VALUES (?,?,?,?,?)";
        String sumSql = "SELECT COALESCE(SUM(monto),0) AS suma FROM pago WHERE id_factura = ?";
        String facturaTotalSql = "SELECT total FROM factura WHERE id_factura = ?";
        String updateFactura = "UPDATE factura SET estado = ? WHERE id_factura = ?";

        boolean prevAuto = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            int newId;
            try (PreparedStatement ps = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getIdFactura());
                ps.setBigDecimal(2, p.getMonto());
                if (p.getFecha() == null) ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
                else ps.setTimestamp(3, p.getFecha());
                ps.setString(4, p.getMetodoPago());
                ps.setString(5, p.getReferencia());
                int affected = ps.executeUpdate();
                if (affected == 0) throw new SQLException("No se insertó el pago.");
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) newId = keys.getInt(1);
                    else throw new SQLException("No se obtuvo id del pago insertado.");
                }
            }

          
            BigDecimal suma = BigDecimal.ZERO;
            try (PreparedStatement psSum = conn.prepareStatement(sumSql)) {
                psSum.setInt(1, p.getIdFactura());
                try (ResultSet rs = psSum.executeQuery()) {
                    if (rs.next()) {
                        suma = rs.getBigDecimal("suma");
                        if (suma == null) suma = BigDecimal.ZERO;
                    }
                }
            }

           
            BigDecimal total = BigDecimal.ZERO;
            try (PreparedStatement psTot = conn.prepareStatement(facturaTotalSql)) {
                psTot.setInt(1, p.getIdFactura());
                try (ResultSet rs = psTot.executeQuery()) {
                    if (rs.next()) {
                        total = rs.getBigDecimal("total");
                        if (total == null) total = BigDecimal.ZERO;
                    }
                }
            }

           
            if (total != null && suma.compareTo(total) >= 0) {
                try (PreparedStatement psUpd = conn.prepareStatement(updateFactura)) {
                    psUpd.setString(1, "Pagada");
                    psUpd.setInt(2, p.getIdFactura());
                    psUpd.executeUpdate();
                }
            }

            conn.commit();
            return newId;
        } catch (SQLException ex) {
            conn.rollback();
            throw ex;
        } finally {
            conn.setAutoCommit(prevAuto);
        }
    }

   
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM pago WHERE id_pago = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /* Helper: mapear ResultSet -> Pago */
    private Pago mapear(ResultSet rs) throws SQLException {
        Pago p = new Pago();
        p.setIdPago(rs.getInt("id_pago"));
        p.setIdFactura(rs.getInt("id_factura"));
        BigDecimal monto = rs.getBigDecimal("monto");
        p.setMonto(monto == null ? BigDecimal.ZERO : monto);
        p.setFecha(rs.getTimestamp("fecha"));
        p.setMetodoPago(rs.getString("metodo_pago"));
        p.setReferencia(rs.getString("referencia"));
        return p;
    }
}
