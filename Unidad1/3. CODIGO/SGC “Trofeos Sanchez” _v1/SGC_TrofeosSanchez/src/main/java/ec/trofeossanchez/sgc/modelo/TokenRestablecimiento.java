package ec.trofeossanchez.sgc.modelo;

import java.time.LocalDateTime;

/**
 * Enlace de restablecimiento de contraseña (RF-SIS-03). En la base de datos
 * solo se guarda el resumen SHA-256 del token; el token original viaja
 * únicamente en el correo del usuario.
 */
public class TokenRestablecimiento {

    private int id;
    private int idUsuario;
    private LocalDateTime fechaExpiracion;
    private boolean usado;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public LocalDateTime getFechaExpiracion() { return fechaExpiracion; }
    public void setFechaExpiracion(LocalDateTime fechaExpiracion) { this.fechaExpiracion = fechaExpiracion; }
    public boolean isUsado() { return usado; }
    public void setUsado(boolean usado) { this.usado = usado; }
}
