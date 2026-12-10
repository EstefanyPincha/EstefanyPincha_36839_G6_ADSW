package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Factura;
import ec.trofeossanchez.sgc.util.Formato;
import java.math.BigDecimal;

/**
 * Métricas del panel de control de facturas (RF-FAC-04): número de facturas,
 * suma del monto total y suma de saldos pendientes. Se calculan recorriendo
 * la colección con un {@link IteradorFacturas}.
 */
public class ResumenFacturas {

    private int cantidad;
    private int pendientes;
    private int parciales;
    private int pagadas;
    private int vencidas;
    private BigDecimal sumaTotal = BigDecimal.ZERO;
    private BigDecimal sumaPagado = BigDecimal.ZERO;
    private BigDecimal sumaSaldo = BigDecimal.ZERO;
    private BigDecimal saldoVencido = BigDecimal.ZERO;

    public static ResumenFacturas calcular(IteradorFacturas it) {
        ResumenFacturas r = new ResumenFacturas();
        it.reiniciar();
        while (it.tieneSiguiente()) {
            Factura f = it.siguiente();
            r.cantidad++;
            r.sumaTotal = r.sumaTotal.add(valor(f.getTotal()));
            r.sumaPagado = r.sumaPagado.add(valor(f.getPagado()));
            r.sumaSaldo = r.sumaSaldo.add(valor(f.getSaldo()));
            switch (f.getEstado() == null ? "" : f.getEstado()) {
                case "Pagada" -> r.pagadas++;
                case "Parcial" -> r.parciales++;
                default -> r.pendientes++;
            }
            if (f.isVencida()) {
                r.vencidas++;
                r.saldoVencido = r.saldoVencido.add(valor(f.getSaldo()));
            }
        }
        return r;
    }

    private static BigDecimal valor(BigDecimal b) {
        return b == null ? BigDecimal.ZERO : b;
    }

    public int getCantidad() { return cantidad; }
    public int getPendientes() { return pendientes; }
    public int getParciales() { return parciales; }
    public int getPagadas() { return pagadas; }
    public int getVencidas() { return vencidas; }
    public BigDecimal getSumaTotal() { return sumaTotal; }
    public BigDecimal getSumaSaldo() { return sumaSaldo; }
    public String getSumaTotalTexto() { return Formato.moneda(sumaTotal); }
    public String getSumaPagadoTexto() { return Formato.moneda(sumaPagado); }
    public String getSumaSaldoTexto() { return Formato.moneda(sumaSaldo); }
    public String getSaldoVencidoTexto() { return Formato.moneda(saldoVencido); }
}
