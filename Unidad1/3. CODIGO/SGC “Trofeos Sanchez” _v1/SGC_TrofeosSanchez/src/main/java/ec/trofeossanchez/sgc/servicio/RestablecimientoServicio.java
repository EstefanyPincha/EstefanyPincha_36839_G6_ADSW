package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.TokenRestablecimientoDAO;
import ec.trofeossanchez.sgc.dao.UsuarioDAO;
import ec.trofeossanchez.sgc.estado.ContextoRestablecimiento;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.TokenRestablecimiento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * Colega "Restablecimiento": caso de uso Restablecer Contraseña (RF-SIS-03).
 * <ul>
 *   <li><b>State</b>: lo que se puede hacer con un enlace lo decide su estado
 *       (vigente, usado, expirado o inexistente).</li>
 *   <li><b>Mediator</b>: pide al mediador que se envíe el enlace y notifica el
 *       cambio; no conoce al servicio de correo ni a la bitácora.</li>
 * </ul>
 */
public class RestablecimientoServicio extends ServicioBase {

    private static final SecureRandom AZAR = new SecureRandom();

    private final UsuarioDAO usuarioDAO;
    private final TokenRestablecimientoDAO tokenDAO;

    public RestablecimientoServicio(MediadorSGC mediador, ConexionBD conexionBD, UsuarioDAO usuarioDAO,
                                    TokenRestablecimientoDAO tokenDAO) {
        super(mediador, conexionBD);
        this.usuarioDAO = usuarioDAO;
        this.tokenDAO = tokenDAO;
    }

    /**
     * Genera el enlace y lo envía al correo registrado. Si el correo no
     * pertenece a una cuenta activa no se envía nada, pero no se informa al
     * solicitante para no revelar qué correos tienen cuenta.
     */
    public void solicitar(String correo) throws ValidacionException, SQLException {
        String limpio = Validador.limpiar(correo);
        if (!Validador.correoValido(limpio)) {
            throw new ValidacionException("Correo electrónico inválido");
        }
        LocalDateTime ahora = LocalDateTime.now();
        byte[] aleatorio = new byte[32];
        AZAR.nextBytes(aleatorio);
        String token = HexFormat.of().formatHex(aleatorio);

        Usuario destinatario = enTransaccion(c -> {
            Usuario u = usuarioDAO.buscarPorCorreo(c, limpio);
            if (u == null || !u.puedeIngresar(ahora.toLocalDate())) {
                return null;
            }
            tokenDAO.anularPendientes(c, u.getId());
            tokenDAO.insertar(c, u.getId(), resumen(token), ahora,
                    ahora.plusMinutes(ContextoRestablecimiento.MINUTOS_VALIDEZ));
            return u;
        });
        if (destinatario == null) {
            notificar(Evento.RESTABLECIMIENTO_SOLICITADO, null, "Correo sin cuenta activa: no se envió enlace");
            return;
        }
        mediador.enviarEnlaceRestablecimiento(destinatario, token, ContextoRestablecimiento.MINUTOS_VALIDEZ);
        notificar(Evento.RESTABLECIMIENTO_SOLICITADO, destinatario,
                "Enlace válido por " + ContextoRestablecimiento.MINUTOS_VALIDEZ + " minutos");
    }

    /** Comprueba el enlace antes de mostrar el formulario de la nueva contraseña. */
    public void comprobar(String token) throws ValidacionException, SQLException {
        enTransaccion(c -> {
            contexto(c, token).abrir();
            return null;
        });
    }

    /** Guarda la nueva contraseña; al notificarlo, el mediador hace enviar el correo de confirmación. */
    public void restablecer(String token, String clave, String repetida) throws ValidacionException, SQLException {
        comprobar(token); // un enlace expirado se informa antes que los errores del formulario
        if (!Validador.claveValida(clave)) {
            throw new ValidacionException(Validador.MSG_CLAVE);
        }
        if (!clave.equals(repetida)) {
            throw new ValidacionException("Las contraseñas no coinciden.");
        }
        Usuario u = enTransaccion(c -> contexto(c, token).restablecer(clave));
        notificar(Evento.CLAVE_RESTABLECIDA, u, "Cuenta " + u.getUsuario());
    }

    private ContextoRestablecimiento contexto(Connection c, String token) throws SQLException {
        TokenRestablecimiento t = Validador.vacio(token) ? null : tokenDAO.buscar(c, resumen(token.trim()));
        Usuario u = t == null ? null : usuarioDAO.buscarPorId(c, t.getIdUsuario());
        return new ContextoRestablecimiento(c, usuarioDAO, tokenDAO, t, u, LocalDateTime.now());
    }

    /** SHA-256 en hexadecimal (64 caracteres): es lo único que se guarda en la BD. */
    private static String resumen(String token) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
