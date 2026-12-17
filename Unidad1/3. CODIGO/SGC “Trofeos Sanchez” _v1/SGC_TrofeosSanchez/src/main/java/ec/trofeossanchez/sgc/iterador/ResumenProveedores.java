package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Proveedor;
import java.util.ArrayList;
import java.util.List;

/**
 * Métricas del panel de control de proveedores (RF-PROV-04): total de
 * activos, total de inactivos y número de facturas asociadas a cada uno.
 */
public class ResumenProveedores {

    private int activos;
    private int inactivos;
    private int facturas;
    private final List<ConteoPanel> facturasPorProveedor = new ArrayList<>();

    public static ResumenProveedores calcular(ColeccionProveedores coleccion) {
        ResumenProveedores r = new ResumenProveedores();
        r.activos = contar(coleccion.crearIteradorActivos());
        r.inactivos = contar(coleccion.crearIteradorInactivos());

        Iterador<Proveedor> it = coleccion.crearIterador();
        int maximo = 0;
        while (it.tieneSiguiente()) {
            int n = it.siguiente().getNumFacturas();
            r.facturas += n;
            maximo = Math.max(maximo, n);
        }
        it.reiniciar();
        while (it.tieneSiguiente()) {
            Proveedor p = it.siguiente();
            r.facturasPorProveedor.add(ConteoPanel.de(p.getRazonSocial(), p.getNumFacturas(), maximo));
        }
        return r;
    }

    private static int contar(Iterador<Proveedor> it) {
        int n = 0;
        while (it.tieneSiguiente()) {
            it.siguiente();
            n++;
        }
        return n;
    }

    public int getActivos() { return activos; }
    public int getInactivos() { return inactivos; }
    public int getFacturas() { return facturas; }
    public List<ConteoPanel> getFacturasPorProveedor() { return facturasPorProveedor; }
}
