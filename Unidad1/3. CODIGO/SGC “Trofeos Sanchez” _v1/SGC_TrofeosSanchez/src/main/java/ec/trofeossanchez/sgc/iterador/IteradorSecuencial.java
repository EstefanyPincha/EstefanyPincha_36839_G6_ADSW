package ec.trofeossanchez.sgc.iterador;

import java.util.NoSuchElementException;

/**
 * PATRÓN ITERATOR — Iterador concreto que recorre todos los elementos de la
 * colección, uno a uno, en su orden.
 *
 * @param <T> tipo de elemento que se recorre
 */
public class IteradorSecuencial<T> implements Iterador<T> {

    private final Coleccion<T> coleccion;
    private int posicion;

    public IteradorSecuencial(Coleccion<T> coleccion) {
        this.coleccion = coleccion;
    }

    @Override
    public boolean tieneSiguiente() {
        return posicion < coleccion.tamanio();
    }

    @Override
    public T siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("No hay más elementos");
        }
        return coleccion.obtener(posicion++);
    }

    @Override
    public void reiniciar() {
        posicion = 0;
    }
}
