package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Factura;

/**
 * PATRÓN ITERATOR — Iterador (interfaz).
 * <p>
 * Define cómo recorrer una colección de facturas sin conocer su estructura
 * interna. Los clientes (servicios, controladores y la vista) solo usan estas
 * operaciones.
 */
public interface IteradorFacturas {

    /** ¿Quedan facturas por recorrer? */
    boolean tieneSiguiente();

    /** Devuelve la siguiente factura y avanza el cursor. */
    Factura siguiente();

    /** Vuelve el cursor al inicio para recorrer otra vez. */
    void reiniciar();
}
