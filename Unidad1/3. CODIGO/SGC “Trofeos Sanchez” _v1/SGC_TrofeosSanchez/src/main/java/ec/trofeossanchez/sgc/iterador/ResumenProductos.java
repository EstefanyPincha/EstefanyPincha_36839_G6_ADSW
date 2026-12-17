package ec.trofeossanchez.sgc.iterador;

import ec.trofeossanchez.sgc.modelo.Producto;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Métricas del panel de control de productos (RF-PROD-04): número total de
 * productos agrupados por categoría.
 */
public class ResumenProductos {

    private int total;
    private final List<ConteoPanel> porCategoria = new ArrayList<>();

    public static ResumenProductos calcular(Iterador<Producto> it) {
        ResumenProductos r = new ResumenProductos();
        Map<String, Integer> conteo = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        while (it.tieneSiguiente()) {
            conteo.merge(it.siguiente().getCategoria(), 1, Integer::sum);
            r.total++;
        }
        int maximo = conteo.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        conteo.forEach((categoria, n) -> r.porCategoria.add(ConteoPanel.de(categoria, n, maximo)));
        return r;
    }

    public int getTotal() { return total; }
    public List<ConteoPanel> getPorCategoria() { return porCategoria; }
}
