package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.dao.TokenRestablecimientoDAO;
import ec.trofeossanchez.sgc.dao.UsuarioDAO;
import ec.trofeossanchez.sgc.modelo.TokenRestablecimiento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * PATRÓN STATE — Contexto del restablecimiento de contraseña (RF-SIS-03).
 * Representa el uso de un enlace: determina su estado y le delega la apertura
 * y el cambio de contraseña.
 */
public class ContextoRestablecimiento {

    public static final int MINUTOS_VALIDEZ = 30; // RF-SIS-03 / RNF-02

    private final Connection conexion;
    private final UsuarioDAO usuarioDAO;
    private final TokenRestablecimientoDAO tokenDAO;
    private final Usuario usuario;
    private EstadoEnlace estado;

    public ContextoRestablecimiento(Connection conexion, UsuarioDAO usuarioDAO, TokenRestablecimientoDAO tokenDAO,
                                    TokenRestablecimiento token, Usuario usuario, LocalDateTime ahora) {
        this.conexion = conexion;
        this.usuarioDAO = usuarioDAO;
        this.tokenDAO = tokenDAO;
        this.usuario = usuario;
        this.estado = estadoInicial(token, usuario, ahora);
    }

    static EstadoEnlace estadoInicial(TokenRestablecimiento t, Usuario u, LocalDateTime ahora) {
        if (t == null || u == null || !u.puedeIngresar(ahora.toLocalDate())) {
            return new EnlaceInexistente();
        }
        if (t.isUsado()) {
            return new EnlaceUsado();
        }
        if (!ahora.isBefore(t.getFechaExpiracion())) {
            return new EnlaceExpirado();
        }
        return new EnlaceVigente();
    }

    public void abrir() throws ValidacionException {
        estado.abrir(this);
    }

    public Usuario restablecer(String claveNueva) throws ValidacionException, SQLException {
        return estado.restablecer(this, claveNueva);
    }

    void cambiarEstado(EstadoEnlace nuevo) {
        this.estado = nuevo;
    }

    public EstadoEnlace getEstado() { return estado; }
    public Usuario getUsuario() { return usuario; }
    Connection getConexion() { return conexion; }
    UsuarioDAO getUsuarioDAO() { return usuarioDAO; }
    TokenRestablecimientoDAO getTokenDAO() { return tokenDAO; }
}
