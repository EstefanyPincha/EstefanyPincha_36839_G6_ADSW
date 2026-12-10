package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Factura de compra con su saldo y estado calculados (RF-FAC). */
public class Factura {

    private int id;
    private String numero;
    private LocalDate fechaEmision;
    private LocalDate fechaVencimiento;
    private int idProveedor;
    private String proveedor;
    private BigDecimal total;
    private BigDecimal pagado;
    private BigDecimal saldo;
    private String estado;
    private String pdfRuta;
    private List<DetalleFactura> detalles = new ArrayList<>();

    /** Días que faltan para el vencimiento (negativo si ya venció). */
    public long getDiasParaVencer() {
        return fechaVencimiento == null ? Long.MAX_VALUE
                : ChronoUnit.DAYS.between(LocalDate.now(), fechaVencimiento);
    }

    /** Clase CSS del estado para la etiqueta de color. */
    public String getEstadoCss() {
        return switch (estado == null ? "" : estado) {
            case "Pagada" -> "st-g";
            case "Parcial" -> "st-y";
            default -> "st-r";
        };
    }

    public String getFechaEmisionTexto() { return Formato.fecha(fechaEmision); }
    public String getFechaVencimientoTexto() { return Formato.fecha(fechaVencimiento); }
    public String getTotalTexto() { return Formato.moneda(total); }
    public String getSaldoTexto() { return Formato.moneda(saldo); }
    public String getFechaEmisionIso() { return Formato.iso(fechaEmision); }
    public String getFechaVencimientoIso() { return Formato.iso(fechaVencimiento); }
    public boolean isTienePagos() { return pagado != null && pagado.signum() > 0; }
    public boolean isVencida() { return saldo != null && saldo.signum() > 0 && getDiasParaVencer() < 0; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public LocalDate getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDate fechaEmision) { this.fechaEmision = fechaEmision; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }
    public int getIdProveedor() { return idProveedor; }
    public void setIdProveedor(int idProveedor) { this.idProveedor = idProveedor; }
    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getPagado() { return pagado; }
    public void setPagado(BigDecimal pagado) { this.pagado = pagado; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getPdfRuta() { return pdfRuta; }
    public void setPdfRuta(String pdfRuta) { this.pdfRuta = pdfRuta; }
    public List<DetalleFactura> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleFactura> detalles) { this.detalles = detalles; }
}
