package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.math.BigDecimal;

/** Ítem de detalle de una factura: producto del catálogo, cantidad y precio (RF-FAC-01). */
public class DetalleFactura {

    private int idProducto;
    private String producto;
    private int cantidad;
    private BigDecimal precioUnitario;

    public BigDecimal getSubtotal() {
        return precioUnitario == null ? BigDecimal.ZERO : precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public String getSubtotalTexto() { return Formato.moneda(getSubtotal()); }

    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
}
