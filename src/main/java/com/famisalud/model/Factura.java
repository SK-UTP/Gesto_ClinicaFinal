package com.famisalud.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Factura {
    private int idFactura;
    private String codigo;
    private int idPaciente;
    private Integer idCita; 
    private BigDecimal total;
    private Timestamp fecha;
    private String estado; 
    private Integer usuarioGenero; 

    // convenience
    private String pacienteNombre;
    private String citaInfo;
    private String usuarioNombre;

    public int getIdFactura() { return idFactura; }
    public void setIdFactura(int idFactura) { this.idFactura = idFactura; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public int getIdPaciente() { return idPaciente; }
    public void setIdPaciente(int idPaciente) { this.idPaciente = idPaciente; }

    public Integer getIdCita() { return idCita; }
    public void setIdCita(Integer idCita) { this.idCita = idCita; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getUsuarioGenero() { return usuarioGenero; }
    public void setUsuarioGenero(Integer usuarioGenero) { this.usuarioGenero = usuarioGenero; }

    public String getPacienteNombre() { return pacienteNombre; }
    public void setPacienteNombre(String pacienteNombre) { this.pacienteNombre = pacienteNombre; }

    public String getCitaInfo() { return citaInfo; }
    public void setCitaInfo(String citaInfo) { this.citaInfo = citaInfo; }

    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
}
