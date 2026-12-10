package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Factura;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * PATRÓN ITERATOR — Agregado concreto.
 * <p>
 * Guarda las facturas consultadas y entrega iteradores para recorrerlas.
 * La lista interna nunca sale de esta clase: el panel de facturas
 * (RF-FAC-04), el filtro por estado (RF-FAC-03), el panel de pagos
 * (RF-PAG-03) y el combo de facturas por pagar (RF-PAG-01) las recorren
 * únicamente con iteradores.
 * <p>
 * También implementa {@link Iterable} adaptando el iterador propio; la vista
 * JSP la recorre con {@code <c:forEach items="${coleccion.recorrido}">}.
 */
public class ColeccionFacturas implements AgregadoFacturas, Iterable<Factura> {

    private final List<Factura> facturas;

    public ColeccionFacturas(List<Factura> facturas) {
        this.facturas = new ArrayList<>(facturas);
    }

    /** Crea una colección nueva con lo que devuelve un iterador (p. ej. uno filtrado). */
    public static ColeccionFacturas desde(IteradorFacturas it) {
        List<Factura> lista = new ArrayList<>();
        while (it.tieneSiguiente()) {
            lista.add(it.siguiente());
        }
        return new ColeccionFacturas(lista);
    }

    /** Las primeras {@code n} facturas de la colección (p. ej. últimas registradas). */
    public ColeccionFacturas primeras(int n) {
        List<Factura> lista = new ArrayList<>();
        IteradorFacturas it = crearIterador();
        while (it.tieneSiguiente() && lista.size() < n) {
            lista.add(it.siguiente());
        }
        return new ColeccionFacturas(lista);
    }

    Factura obtener(int indice) {
        return facturas.get(indice);
    }

    @Override
    public int tamanio() {
        return facturas.size();
    }

    /** Para la vista: {@code ${facturas.size()}} y {@code ${facturas.vacia}}. */
    public int size() {
        return facturas.size();
    }

    public boolean isVacia() {
        return facturas.isEmpty();
    }

    /** Iterador nuevo para {@code <c:forEach>} (JSTL recorre objetos {@link Iterator}). */
    public Iterator<Factura> getRecorrido() {
        return iterator();
    }

    @Override
    public IteradorFacturas crearIterador() {
        return new IteradorSecuencial(this);
    }

    @Override
    public IteradorFacturas crearIteradorPorEstado(String estado) {
        return new IteradorFiltrado(crearIterador(), f -> estado.equalsIgnoreCase(f.getEstado()));
    }

    @Override
    public IteradorFacturas crearIteradorConSaldo() {
        return new IteradorFiltrado(crearIterador(), f -> f.getSaldo() != null && f.getSaldo().signum() > 0);
    }

    @Override
    public IteradorFacturas crearIteradorVencidas() {
        return new IteradorFiltrado(crearIterador(), Factura::isVencida);
    }

    /** Adaptador hacia {@link java.util.Iterator} usando el iterador propio. */
    @Override
    public Iterator<Factura> iterator() {
        IteradorFacturas it = crearIterador();
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return it.tieneSiguiente();
            }

            @Override
            public Factura next() {
                if (!it.tieneSiguiente()) {
                    throw new NoSuchElementException();
                }
                return it.siguiente();
            }
        };
    }
}
