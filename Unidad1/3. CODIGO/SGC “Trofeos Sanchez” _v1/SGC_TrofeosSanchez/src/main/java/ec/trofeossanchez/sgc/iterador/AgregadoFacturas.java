package ec.trofeossanchez.sgc.iterador;

/**
 * PATRÓN ITERATOR — Agregado (interfaz).
 * <p>
 * Toda colección de facturas sabe crear los iteradores que la recorren.
 */
public interface AgregadoFacturas {

    /** Recorre todas las facturas en el orden de la colección. */
    IteradorFacturas crearIterador();

    /** Recorre solo las facturas con el estado indicado (Pendiente, Parcial o Pagada). */
    IteradorFacturas crearIteradorPorEstado(String estado);

    /** Recorre solo las facturas con saldo pendiente (candidatas a pago). */
    IteradorFacturas crearIteradorConSaldo();

    /** Recorre solo las facturas vencidas con saldo pendiente. */
    IteradorFacturas crearIteradorVencidas();

    int tamanio();
}
