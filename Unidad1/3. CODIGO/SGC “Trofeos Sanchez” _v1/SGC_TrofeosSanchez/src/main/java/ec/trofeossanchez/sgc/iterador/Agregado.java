package ec.trofeossanchez.sgc.iterador;

/**
 * PATRÓN ITERATOR — Agregado (interfaz).
 * <p>
 * Toda colección del SGC sabe crear el iterador que la recorre. Cada
 * colección concreta añade sus iteradores filtrados (por estado, con saldo,
 * activas, inactivas...).
 *
 * @param <T> tipo de elemento de la colección
 */
public interface Agregado<T> {

    /** Recorre todos los elementos en el orden de la colección. */
    Iterador<T> crearIterador();

    int tamanio();
}
