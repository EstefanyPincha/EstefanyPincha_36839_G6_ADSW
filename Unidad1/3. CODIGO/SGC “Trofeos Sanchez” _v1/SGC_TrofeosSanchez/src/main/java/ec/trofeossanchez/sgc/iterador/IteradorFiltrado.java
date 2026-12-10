package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Factura;
import java.util.NoSuchElementException;
import java.util.function.Predicate;

/**
 * PATRÓN ITERATOR — Iterador concreto que solo entrega las facturas que
 * cumplen una condición (por estado, con saldo, vencidas). Envuelve a otro
 * iterador y se adelanta hasta la siguiente factura válida.
 */
public class IteradorFiltrado implements IteradorFacturas {

    private final IteradorFacturas base;
    private final Predicate<Factura> condicion;
    private Factura proxima;

    public IteradorFiltrado(IteradorFacturas base, Predicate<Factura> condicion) {
        this.base = base;
        this.condicion = condicion;
    }

    @Override
    public boolean tieneSiguiente() {
        while (proxima == null && base.tieneSiguiente()) {
            Factura f = base.siguiente();
            if (condicion.test(f)) {
                proxima = f;
            }
        }
        return proxima != null;
    }

    @Override
    public Factura siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("No hay más facturas que cumplan la condición");
        }
        Factura f = proxima;
        proxima = null;
        return f;
    }

    @Override
    public void reiniciar() {
        base.reiniciar();
        proxima = null;
    }
}
