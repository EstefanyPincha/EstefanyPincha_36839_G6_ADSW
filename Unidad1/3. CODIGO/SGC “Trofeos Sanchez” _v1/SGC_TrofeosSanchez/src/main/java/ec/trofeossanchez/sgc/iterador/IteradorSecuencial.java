package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Factura;
import java.util.NoSuchElementException;

/**
 * PATRÓN ITERATOR — Iterador concreto que recorre todas las facturas de la
 * colección, una a una, en su orden (fecha de emisión descendente).
 */
public class IteradorSecuencial implements IteradorFacturas {

    private final ColeccionFacturas coleccion;
    private int posicion;

    public IteradorSecuencial(ColeccionFacturas coleccion) {
        this.coleccion = coleccion;
    }

    @Override
    public boolean tieneSiguiente() {
        return posicion < coleccion.tamanio();
    }

    @Override
    public Factura siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("No hay más facturas");
        }
        return coleccion.obtener(posicion++);
    }

    @Override
    public void reiniciar() {
        posicion = 0;
    }
}
