package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Fila del listado de pagos (RF-PAG-02). Si la factura aún no tiene pagos,
 * {@code idPago} es nulo y la fila representa el saldo pendiente.
 */
public class Pago {

    private Integer idPago;
    private int idFactura;
    private String numeroFactura;
    private String proveedor;
    private BigDecimal monto;
    private LocalDate fechaPago;
    private String formaPago;
    private BigDecimal saldoFactura;
    private String estadoFactura;
    private String numTransferencia;
    private String numDocumento;
    private String numCheque;
    private String evidenciaRuta;

    public String getMontoTexto() { return Formato.moneda(monto); }
    public String getFechaPagoTexto() { return Formato.fecha(fechaPago); }
    public String getSaldoTexto() { return Formato.moneda(saldoFactura); }
    public String getFormaPagoTexto() { return formaPago == null ? "—" : formaPago; }

    public String getEstadoCss() {
        return switch (estadoFactura == null ? "" : estadoFactura) {
            case "Pagada" -> "st-g";
            case "Parcial" -> "st-y";
            default -> "st-r";
        };
    }

    public Integer getIdPago() { return idPago; }
    public void setIdPago(Integer idPago) { this.idPago = idPago; }
    public int getIdFactura() { return idFactura; }
    public void setIdFactura(int idFactura) { this.idFactura = idFactura; }
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }
    public String getProveedor() { return proveedor; }
    public void setProveedor(String proveedor) { this.proveedor = proveedor; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public LocalDate getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDate fechaPago) { this.fechaPago = fechaPago; }
    public String getFormaPago() { return formaPago; }
    public void setFormaPago(String formaPago) { this.formaPago = formaPago; }
    public BigDecimal getSaldoFactura() { return saldoFactura; }
    public void setSaldoFactura(BigDecimal saldoFactura) { this.saldoFactura = saldoFactura; }
    public String getEstadoFactura() { return estadoFactura; }
    public void setEstadoFactura(String estadoFactura) { this.estadoFactura = estadoFactura; }
    public String getNumTransferencia() { return numTransferencia; }
    public void setNumTransferencia(String numTransferencia) { this.numTransferencia = numTransferencia; }
    public String getNumDocumento() { return numDocumento; }
    public void setNumDocumento(String numDocumento) { this.numDocumento = numDocumento; }
    public String getNumCheque() { return numCheque; }
    public void setNumCheque(String numCheque) { this.numCheque = numCheque; }
    public String getEvidenciaRuta() { return evidenciaRuta; }
    public void setEvidenciaRuta(String evidenciaRuta) { this.evidenciaRuta = evidenciaRuta; }
    public String getFechaPagoIso() { return Formato.iso(fechaPago); }
}
