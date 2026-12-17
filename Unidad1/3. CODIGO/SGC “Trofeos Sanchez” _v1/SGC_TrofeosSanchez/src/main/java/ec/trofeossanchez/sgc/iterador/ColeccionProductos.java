package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Producto;
import java.util.List;

/**
 * PATRÓN ITERATOR — Agregado concreto de productos: lo recorren el listado
 * y el panel de control (RF-PROD-04).
 */
public class ColeccionProductos extends Coleccion<Producto> {

    public ColeccionProductos(List<Producto> productos) {
        super(productos);
    }
}
