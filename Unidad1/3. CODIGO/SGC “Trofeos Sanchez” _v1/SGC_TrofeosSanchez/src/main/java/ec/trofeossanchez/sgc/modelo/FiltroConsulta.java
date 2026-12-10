package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/**
 * Criterios de filtrado combinables de los listados (RF-FAC-03,
 * RF-PAG-02, RF-CAT-03).
 */
public class FiltroConsulta {

    private LocalDate desde;
    private LocalDate hasta;
    private Integer idProveedor;
    private Integer idCategoria;
    private String estado;
    private String texto;

    /** Devuelve un mensaje de error o {@code null} si los filtros son válidos. */
    public String validar() {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            return "Rango de fechas inválido: la fecha inicio debe ser menor o igual a la fecha fin.";
        }
        return null;
    }

    /** Parámetros codificados para reconstruir el filtro en un enlace. */
    public String getQueryString() {
        StringBuilder sb = new StringBuilder();
        agregar(sb, "desde", Formato.iso(desde));
        agregar(sb, "hasta", Formato.iso(hasta));
        agregar(sb, "proveedor", idProveedor == null ? "" : idProveedor.toString());
        agregar(sb, "categoria", idCategoria == null ? "" : idCategoria.toString());
        agregar(sb, "estado", estado);
        agregar(sb, "texto", texto);
        return sb.toString();
    }

    private static void agregar(StringBuilder sb, String nombre, String valor) {
        if (valor == null || valor.isBlank()) {
            return;
        }
        if (!sb.isEmpty()) {
            sb.append('&');
        }
        sb.append(nombre).append('=').append(URLEncoder.encode(valor, StandardCharsets.UTF_8));
    }

    public String getDesdeIso() { return Formato.iso(desde); }
    public String getHastaIso() { return Formato.iso(hasta); }

    public LocalDate getDesde() { return desde; }
    public void setDesde(LocalDate desde) { this.desde = desde; }
    public LocalDate getHasta() { return hasta; }
    public void setHasta(LocalDate hasta) { this.hasta = hasta; }
    public Integer getIdProveedor() { return idProveedor; }
    public void setIdProveedor(Integer idProveedor) { this.idProveedor = idProveedor; }
    public Integer getIdCategoria() { return idCategoria; }
    public void setIdCategoria(Integer idCategoria) { this.idCategoria = idCategoria; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
}
