package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Categoria;

/**
 * Métricas del panel de control de categorías (RF-CAT-04): activas,
 * inactivas y número de proveedores y productos asociados. El detalle por
 * categoría lo entrega el recorrido de la propia colección.
 */
public class ResumenCategorias {

    private int activas;
    private int inactivas;
    private int proveedores;
    private int productos;

    public static ResumenCategorias calcular(ColeccionCategorias coleccion) {
        ResumenCategorias r = new ResumenCategorias();
        r.activas = r.acumular(coleccion.crearIteradorActivas());
        r.inactivas = r.acumular(coleccion.crearIteradorInactivas());
        return r;
    }

    /** Suma los asociados de las categorías recorridas y devuelve cuántas fueron. */
    private int acumular(Iterador<Categoria> it) {
        int cantidad = 0;
        while (it.tieneSiguiente()) {
            Categoria c = it.siguiente();
            cantidad++;
            proveedores += c.getNumProveedores();
            productos += c.getNumProductos();
        }
        return cantidad;
    }

    public int getActivas() { return activas; }
    public int getInactivas() { return inactivas; }
    public int getProveedores() { return proveedores; }
    public int getProductos() { return productos; }
}
