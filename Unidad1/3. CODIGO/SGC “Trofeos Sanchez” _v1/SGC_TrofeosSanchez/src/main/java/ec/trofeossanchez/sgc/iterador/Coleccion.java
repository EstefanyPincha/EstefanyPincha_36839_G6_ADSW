package ec.trofeossanchez.sgc.iterador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * PATRÓN ITERATOR — Agregado base.
 * <p>
 * Guarda los elementos consultados y entrega iteradores para recorrerlos. La
 * lista interna nunca sale de esta clase: servicios, paneles y vistas
 * recorren la colección únicamente con iteradores.
 * <p>
 * También implementa {@link Iterable} adaptando el iterador propio; la vista
 * JSP la recorre con {@code <c:forEach items="${coleccion.recorrido}">}.
 *
 * @param <T> tipo de elemento de la colección
 */
public abstract class Coleccion<T> implements Agregado<T>, Iterable<T> {

    private final List<T> elementos;

    protected Coleccion(List<T> elementos) {
        this.elementos = new ArrayList<>(elementos);
    }

    /** Reúne en una lista lo que entrega un iterador (hasta {@code maximo} elementos). */
    protected static <E> List<E> reunir(Iterador<E> it, int maximo) {
        List<E> lista = new ArrayList<>();
        while (lista.size() < maximo && it.tieneSiguiente()) {
            lista.add(it.siguiente());
        }
        return lista;
    }

    T obtener(int indice) {
        return elementos.get(indice);
    }

    @Override
    public int tamanio() {
        return elementos.size();
    }

    /** Para la vista: {@code ${coleccion.size()}} y {@code ${coleccion.vacia}}. */
    public int size() {
        return elementos.size();
    }

    public boolean isVacia() {
        return elementos.isEmpty();
    }

    @Override
    public Iterador<T> crearIterador() {
        return new IteradorSecuencial<>(this);
    }

    /** Iterador que solo entrega los elementos que cumplen la condición. */
    protected Iterador<T> crearIteradorFiltrado(Predicate<T> condicion) {
        return new IteradorFiltrado<>(crearIterador(), condicion);
    }

    /** Iterador nuevo para {@code <c:forEach>} (JSTL recorre objetos {@link Iterator}). */
    public Iterator<T> getRecorrido() {
        return iterator();
    }

    /** Adaptador hacia {@link java.util.Iterator} usando el iterador propio. */
    @Override
    public Iterator<T> iterator() {
        Iterador<T> it = crearIterador();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return it.tieneSiguiente();
            }

            @Override
            public T next() {
                if (!it.tieneSiguiente()) {
                    throw new NoSuchElementException();
                }
                return it.siguiente();
            }
        };
    }
}
