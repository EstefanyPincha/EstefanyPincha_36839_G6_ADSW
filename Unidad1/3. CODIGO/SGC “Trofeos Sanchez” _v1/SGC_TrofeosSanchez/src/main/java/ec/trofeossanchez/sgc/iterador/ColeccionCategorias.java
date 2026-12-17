package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Categoria;
import java.util.List;

/**
 * PATRÓN ITERATOR — Agregado concreto de categorias: lo recorren el listado
 * y el panel de control (RF-CAT-04).
 */
public class ColeccionCategorias extends Coleccion<Categoria> {

    public ColeccionCategorias(List<Categoria> categorias) {
        super(categorias);
    }

    /** Recorre solo las categorías activas. */
    public Iterador<Categoria> crearIteradorActivas() {
        return crearIteradorFiltrado(Categoria::isActivo);
    }

    /** Recorre solo las categorías inactivas. */
    public Iterador<Categoria> crearIteradorInactivas() {
        return crearIteradorFiltrado(c -> !c.isActivo());
    }
}
