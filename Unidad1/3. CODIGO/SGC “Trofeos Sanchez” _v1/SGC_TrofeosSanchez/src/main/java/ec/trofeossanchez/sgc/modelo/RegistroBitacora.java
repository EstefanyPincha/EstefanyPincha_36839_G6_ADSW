package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.time.LocalDateTime;

/** Entrada de la bitácora de auditoría (RNF-07 / RNF-08). */
public class RegistroBitacora {

    private long id;
    private String usuario;
    private LocalDateTime fecha;
    private String accion;
    private String detalle;

    public String getFechaTexto() {
        return Formato.fechaHora(fecha);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
}
