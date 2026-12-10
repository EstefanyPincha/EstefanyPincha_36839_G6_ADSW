package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.math.BigDecimal;

/** Métricas del panel de control de pagos (RF-PAG-03). */
public class ResumenPagos {

    private int numPagos;
    private BigDecimal totalPagado = BigDecimal.ZERO;
    private BigDecimal totalPendiente = BigDecimal.ZERO;
    private int facturasVencidas;
    private BigDecimal saldoVencido = BigDecimal.ZERO;

    public void sumarPago(BigDecimal monto) {
        numPagos++;
        totalPagado = totalPagado.add(monto == null ? BigDecimal.ZERO : monto);
    }

    public void sumarFactura(Factura f) {
        BigDecimal saldo = f.getSaldo() == null ? BigDecimal.ZERO : f.getSaldo();
        totalPendiente = totalPendiente.add(saldo);
        if (f.isVencida()) {
            facturasVencidas++;
            saldoVencido = saldoVencido.add(saldo);
        }
    }

    public int getNumPagos() { return numPagos; }
    public int getFacturasVencidas() { return facturasVencidas; }
    public String getTotalPagadoTexto() { return Formato.moneda(totalPagado); }
    public String getTotalPendienteTexto() { return Formato.moneda(totalPendiente); }
    public String getSaldoVencidoTexto() { return Formato.moneda(saldoVencido); }
}
