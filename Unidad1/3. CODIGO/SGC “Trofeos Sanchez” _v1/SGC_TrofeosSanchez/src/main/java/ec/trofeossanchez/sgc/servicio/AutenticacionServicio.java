package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.UsuarioDAO;
import ec.trofeossanchez.sgc.estado.ContextoAutenticacion;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Colega "Autenticación": casos de uso Iniciar Sesión (RF-SIS-01) y Cerrar
 * Sesión (RF-SIS-02).
 * <p>
 * La lógica del intento la resuelve el <b>patrón State</b>: el servicio crea
 * el {@link ContextoAutenticacion}, que delega en el estado de la cuenta
 * (Activa, Bloqueada, Inactiva o SinCuenta). Al terminar, los eventos del
 * intento se notifican al mediador, que los audita en la bitácora.
 */
public class AutenticacionServicio extends ServicioBase {

    private final UsuarioDAO usuarioDAO;

    public AutenticacionServicio(MediadorSGC mediador, ConexionBD conexionBD, UsuarioDAO usuarioDAO) {
        super(mediador, conexionBD);
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario autenticar(String login, String clave) throws ValidacionException, SQLException {
        if (Validador.vacio(login) || Validador.vacio(clave)) {
            throw new ValidacionException("Ingrese su usuario y contraseña.");
        }
        String loginLimpio = login.trim();
        ContextoAutenticacion ctx = null;
        boolean confirmado = false;
        try (Connection c = conexionBD.getConexion()) {
            c.setAutoCommit(false);
            try {
                Usuario u = usuarioDAO.buscarPorUsuario(c, loginLimpio);
                ctx = new ContextoAutenticacion(c, usuarioDAO, u, loginLimpio, LocalDateTime.now());
                Usuario autenticado = ctx.autenticar(clave);
                c.commit();
                confirmado = true;
                autenticado.setPasswordHash(null); // el hash no viaja a la sesión
                return autenticado;
            } catch (ValidacionException e) {
                c.commit(); // se guardan el contador de intentos y el bloqueo
                confirmado = true;
                throw e;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } finally {
            if (confirmado && ctx != null) {
                Usuario actor = actorDe(ctx);
                for (ContextoAutenticacion.EventoLogin ev : ctx.getEventos()) {
                    notificar(ev.evento(), actor, ev.detalle());
                }
            }
        }
    }

    public void registrarCierre(Usuario usuario, String detalle) {
        notificar(Evento.CIERRE_SESION, usuario, detalle);
    }

    private static Usuario actorDe(ContextoAutenticacion ctx) {
        if (ctx.getUsuario() != null) {
            return ctx.getUsuario();
        }
        Usuario desconocido = new Usuario(); // id 0: la bitácora guarda solo el login ingresado
        String login = ctx.getLoginIngresado();
        desconocido.setUsuario(login.length() > 30 ? login.substring(0, 30) : login);
        return desconocido;
    }
}
