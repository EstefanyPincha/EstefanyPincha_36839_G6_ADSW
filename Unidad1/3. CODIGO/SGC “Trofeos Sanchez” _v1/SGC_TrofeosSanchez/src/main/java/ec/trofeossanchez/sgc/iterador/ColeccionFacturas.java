package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Factura;
import java.util.List;

/**
 * PATRÓN ITERATOR — Agregado concreto de facturas.
 * <p>
 * La recorren con iteradores el panel de facturas (RF-FAC-04), el filtro por
 * estado (RF-FAC-03), el panel de pagos (RF-PAG-03), el combo de facturas por
 * pagar (RF-PAG-01) y la validación de saldo al inactivar un proveedor
 * (RF-PROV-05).
 */
public class ColeccionFacturas extends Coleccion<Factura> {

    public ColeccionFacturas(List<Factura> facturas) {
        super(facturas);
    }

    /** Crea una colección nueva con lo que devuelve un iterador (p. ej. uno filtrado). */
    public static ColeccionFacturas desde(Iterador<Factura> it) {
        return new ColeccionFacturas(reunir(it, Integer.MAX_VALUE));
    }

    /** Las primeras {@code n} facturas de la colección (p. ej. últimas registradas). */
    public ColeccionFacturas primeras(int n) {
        return new ColeccionFacturas(reunir(crearIterador(), n));
    }

    /** Recorre solo las facturas con el estado indicado (Pendiente, Parcial o Pagada). */
    public Iterador<Factura> crearIteradorPorEstado(String estado) {
        return crearIteradorFiltrado(f -> estado.equalsIgnoreCase(f.getEstado()));
    }

    /** Recorre solo las facturas con saldo pendiente. */
    public Iterador<Factura> crearIteradorConSaldo() {
        return crearIteradorFiltrado(f -> f.getSaldo() != null && f.getSaldo().signum() > 0);
    }

    /** Recorre solo las facturas vencidas con saldo pendiente. */
    public Iterador<Factura> crearIteradorVencidas() {
        return crearIteradorFiltrado(Factura::isVencida);
    }
}
