package com.famisalud.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Pago {
    private int idPago;
    private int idFactura;
    private BigDecimal monto;
    private Timestamp fecha;
    private String metodoPago;
    private String referencia;

    // Constructors (vacío + opcional)
    public Pago() {}

    public Pago(int idFactura, BigDecimal monto, Timestamp fecha, String metodoPago, String referencia) {
        this.idFactura = idFactura;
        this.monto = monto;
        this.fecha = fecha;
        this.metodoPago = metodoPago;
        this.referencia = referencia;
    }

    // Getters y setters
    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public int getIdFactura() {
        return idFactura;
    }

    public void setIdFactura(int idFactura) {
        this.idFactura = idFactura;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public void setMonto(BigDecimal monto) {
        this.monto = monto;
    }

    public Timestamp getFecha() {
        return fecha;
    }

    public void setFecha(Timestamp fecha) {
        this.fecha = fecha;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    @Override
    public String toString() {
        return "Pago{" +
                "idPago=" + idPago +
                ", idFactura=" + idFactura +
                ", monto=" + monto +
                ", fecha=" + fecha +
                ", metodoPago='" + metodoPago + '\'' +
                ", referencia='" + referencia + '\'' +
                '}';
    }
}
