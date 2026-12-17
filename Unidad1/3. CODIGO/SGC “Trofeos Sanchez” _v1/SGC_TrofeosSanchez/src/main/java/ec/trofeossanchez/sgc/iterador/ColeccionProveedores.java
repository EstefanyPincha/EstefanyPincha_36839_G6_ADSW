package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Proveedor;
import java.util.List;

/**
 * PATRÓN ITERATOR — Agregado concreto de proveedores: lo recorren el listado
 * y el panel de control (RF-PROV-04).
 */
public class ColeccionProveedores extends Coleccion<Proveedor> {

    public ColeccionProveedores(List<Proveedor> proveedores) {
        super(proveedores);
    }

    /** Recorre solo los proveedores activos. */
    public Iterador<Proveedor> crearIteradorActivos() {
        return crearIteradorFiltrado(Proveedor::isActivo);
    }

    /** Recorre solo los proveedores inactivos. */
    public Iterador<Proveedor> crearIteradorInactivos() {
        return crearIteradorFiltrado(p -> !p.isActivo());
    }
}
