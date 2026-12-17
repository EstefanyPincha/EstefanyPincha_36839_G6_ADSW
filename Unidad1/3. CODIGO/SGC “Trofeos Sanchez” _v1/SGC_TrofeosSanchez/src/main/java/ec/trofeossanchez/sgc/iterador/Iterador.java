package ec.trofeossanchez.sgc.iterador;

/**
 * PATRÓN ITERATOR — Iterador (interfaz).
 * <p>
 * Define cómo recorrer una colección (facturas, categorías, proveedores o
 * productos) sin conocer su estructura interna. Los clientes (servicios,
 * controladores y la vista) solo usan estas operaciones.
 *
 * @param <T> tipo de elemento que se recorre
 */
public interface Iterador<T> {

    /** ¿Quedan elementos por recorrer? */
    boolean tieneSiguiente();

    /** Devuelve el siguiente elemento y avanza el cursor. */
    T siguiente();

    /** Vuelve el cursor al inicio para recorrer otra vez. */
    void reiniciar();
}
