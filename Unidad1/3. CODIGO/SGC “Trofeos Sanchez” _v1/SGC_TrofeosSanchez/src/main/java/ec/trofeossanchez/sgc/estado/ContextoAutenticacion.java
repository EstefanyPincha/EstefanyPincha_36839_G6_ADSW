package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.dao.UsuarioDAO;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/**
 * PATRÓN STATE — Contexto.
 * <p>
 * Representa un intento de inicio de sesión sobre una cuenta. Guarda el
 * estado actual de la cuenta y le delega la autenticación; los estados
 * cambian el estado del contexto con {@link #cambiarEstado(EstadoCuenta)}.
 * Los eventos que se producen (intento fallido, bloqueo, inicio) se acumulan
 * y el servicio los envía al mediador cuando la transacción termina.
 */
public class ContextoAutenticacion {

    public static final int MAX_INTENTOS = 5;
    public static final int MINUTOS_BLOQUEO = 15;
    public static final String MSG_CREDENCIALES = "Usuario o contraseña incorrectos";
    public static final String MSG_INACTIVA = "La cuenta se encuentra inactiva. Comuníquese con el Administrador.";

    /** Evento pendiente de notificar al mediador. */
    public record EventoLogin(Evento evento, String detalle) {
    }

    private final Connection conexion;
    private final UsuarioDAO usuarioDAO;
    private final Usuario usuario;
    private final String loginIngresado;
    private final LocalDateTime ahora;
    private final List<EventoLogin> eventos = new ArrayList<>();
    private EstadoCuenta estado;

    public ContextoAutenticacion(Connection conexion, UsuarioDAO usuarioDAO, Usuario usuario,
                                 String loginIngresado, LocalDateTime ahora) {
        this.conexion = conexion;
        this.usuarioDAO = usuarioDAO;
        this.usuario = usuario;
        this.loginIngresado = loginIngresado;
        this.ahora = ahora;
        this.estado = estadoInicial(usuario, ahora);
    }

    /** Determina en qué estado se encuentra la cuenta al momento del intento. */
    static EstadoCuenta estadoInicial(Usuario u, LocalDateTime ahora) {
        if (u == null) {
            return new EstadoSinCuenta();
        }
        LocalDate fin = u.getFechaFinalizacion();
        if (!u.isActivo() || (fin != null && !fin.isAfter(ahora.toLocalDate()))) {
            return new EstadoInactiva();
        }
        if (u.getBloqueadoHasta() != null) {
            return new EstadoBloqueada();
        }
        return new EstadoActiva();
    }

    /** Delega el intento en el estado actual. */
    public Usuario autenticar(String clave) throws ValidacionException, SQLException {
        return estado.autenticar(this, clave);
    }

    public void cambiarEstado(EstadoCuenta nuevo) {
        this.estado = nuevo;
    }

    boolean claveCorrecta(String clave) {
        try {
            return clave != null && BCrypt.checkpw(clave, usuario.getPasswordHash());
        } catch (IllegalArgumentException e) {
            return false; // hash con formato inválido
        }
    }

    void registrarEvento(Evento evento, String detalle) {
        eventos.add(new EventoLogin(evento, detalle));
    }

    public EstadoCuenta getEstado() { return estado; }
    public List<EventoLogin> getEventos() { return eventos; }
    public Usuario getUsuario() { return usuario; }
    public String getLoginIngresado() { return loginIngresado; }
    Connection getConexion() { return conexion; }
    UsuarioDAO getUsuarioDAO() { return usuarioDAO; }
    LocalDateTime getAhora() { return ahora; }
}
