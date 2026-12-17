package ec.trofeossanchez.sgc.iterador;

import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * PATRÓN ITERATOR — Iterador concreto que solo entrega los elementos que
 * cumplen una condición (facturas con saldo, categorías activas...). Envuelve
 * a otro iterador y se adelanta hasta el siguiente elemento válido.
 *
 * @param <T> tipo de elemento que se recorre
 */
public class IteradorFiltrado<T> implements Iterador<T> {

    private final Iterador<T> base;
    private final Predicate<T> condicion;
    private T proximo;

    public IteradorFiltrado(Iterador<T> base, Predicate<T> condicion) {
        this.base = base;
        this.condicion = condicion;
    }

    @Override
    public boolean tieneSiguiente() {
        while (proximo == null && base.tieneSiguiente()) {
            T elemento = base.siguiente();
            if (condicion.test(elemento)) {
                proximo = elemento;
            }
        }
        return proximo != null;
    }

    @Override
    public T siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("No hay más elementos que cumplan la condición");
        }
        T elemento = proximo;
        proximo = null;
        return elemento;
    }

    @Override
    public void reiniciar() {
        base.reiniciar();
        proximo = null;
    }
}
