package ec.trofeossanchez.sgc.modelo;

import ec.trofeossanchez.sgc.util.Formato;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Cuenta de usuario del sistema (RF-SIS-01, RF-SIS-04, RF-SIS-05). */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String nombre;
    private String usuario;
    private String correo;
    private String telefono;
    private transient String passwordHash;
    private Rol rol;
    private boolean activo = true;
    private LocalDateTime fechaCreacion;
    private LocalDate fechaFinalizacion;
    private int intentosFallidos;
    private LocalDateTime bloqueadoHasta;

    /** Iniciales para el avatar de la barra superior. */
    public String getIniciales() {
        if (nombre == null || nombre.isBlank()) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        String ini = partes[0].substring(0, 1);
        if (partes.length > 1) {
            ini += partes[1].substring(0, 1);
        }
        return ini.toUpperCase();
    }

    /** Cuenta activa y sin fecha de finalización cumplida (RF-SIS-05). */
    public boolean puedeIngresar(LocalDate hoy) {
        return activo && (fechaFinalizacion == null || fechaFinalizacion.isAfter(hoy));
    }

    public String getFechaCreacionTexto() {
        return fechaCreacion == null ? "—" : Formato.fecha(fechaCreacion.toLocalDate());
    }

    public String getFechaFinalizacionTexto() {
        return Formato.fecha(fechaFinalizacion);
    }

    public String getFechaFinalizacionIso() {
        return Formato.iso(fechaFinalizacion);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public LocalDate getFechaFinalizacion() { return fechaFinalizacion; }
    public void setFechaFinalizacion(LocalDate fechaFinalizacion) { this.fechaFinalizacion = fechaFinalizacion; }
    public int getIntentosFallidos() { return intentosFallidos; }
    public void setIntentosFallidos(int intentosFallidos) { this.intentosFallidos = intentosFallidos; }
    public LocalDateTime getBloqueadoHasta() { return bloqueadoHasta; }
    public void setBloqueadoHasta(LocalDateTime bloqueadoHasta) { this.bloqueadoHasta = bloqueadoHasta; }
}
