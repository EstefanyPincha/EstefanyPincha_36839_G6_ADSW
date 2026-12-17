package ec.trofeossanchez.sgc.iterador;

/** Fila de un panel de control: etiqueta, cantidad y ancho de su barra (0 a 100). */
public record ConteoPanel(String etiqueta, int cantidad, int porcentaje) {

    static ConteoPanel de(String etiqueta, int cantidad, int maximo) {
        return new ConteoPanel(etiqueta, cantidad, maximo == 0 ? 0 : cantidad * 100 / maximo);
    }

    // Getters para EL en las vistas JSP
    public String getEtiqueta() { return etiqueta; }
    public int getCantidad() { return cantidad; }
    public int getPorcentaje() { return porcentaje; }
}
