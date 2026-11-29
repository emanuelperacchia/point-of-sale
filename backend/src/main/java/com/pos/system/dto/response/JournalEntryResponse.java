package com.pos.system.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class JournalEntryResponse {
    private Long id;
    private LocalDateTime fecha;
    private String descripcion;
    private Long referenciaId;
    private String referenciaType;
    private String estado;
    private LocalDateTime createdAt;
    private List<JournalLineResponse> lineas;

    public JournalEntryResponse() {}

    public JournalEntryResponse(Long id, LocalDateTime fecha, String descripcion) {
        this.id = id;
        this.fecha = fecha;
        this.descripcion = descripcion;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Long getReferenciaId() { return referenciaId; }
    public void setReferenciaId(Long referenciaId) { this.referenciaId = referenciaId; }
    public String getReferenciaType() { return referenciaType; }
    public void setReferenciaType(String referenciaType) { this.referenciaType = referenciaType; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<JournalLineResponse> getLineas() { return lineas; }
    public void setLineas(List<JournalLineResponse> lineas) { this.lineas = lineas; }

    public static class JournalLineResponse {
        private Long id;
        private Long cuentaId;
        private String cuentaCodigo;
        private String cuentaNombre;
        private String tipo;
        private BigDecimal monto;

        public JournalLineResponse() {}

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Long getCuentaId() { return cuentaId; }
        public void setCuentaId(Long cuentaId) { this.cuentaId = cuentaId; }
        public String getCuentaCodigo() { return cuentaCodigo; }
        public void setCuentaCodigo(String cuentaCodigo) { this.cuentaCodigo = cuentaCodigo; }
        public String getCuentaNombre() { return cuentaNombre; }
        public void setCuentaNombre(String cuentaNombre) { this.cuentaNombre = cuentaNombre; }
        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public BigDecimal getMonto() { return monto; }
        public void setMonto(BigDecimal monto) { this.monto = monto; }
    }
}
