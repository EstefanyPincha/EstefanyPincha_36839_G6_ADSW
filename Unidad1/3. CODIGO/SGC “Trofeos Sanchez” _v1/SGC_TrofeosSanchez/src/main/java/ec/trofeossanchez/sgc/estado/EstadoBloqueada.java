package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.SQLException;
import java.time.Duration;

/**
 * PATRÓN STATE — Estado concreto: cuenta bloqueada temporalmente.
 * <ul>
 *   <li>Mientras dura el bloqueo rechaza todo intento, incluso con la clave
 *       correcta, indicando los minutos restantes.</li>
 *   <li>Cumplidos los 15 minutos, desbloquea la cuenta, pasa a
 *       {@link EstadoActiva} y le delega el intento.</li>
 * </ul>
 */
public class EstadoBloqueada implements EstadoCuenta {

    static String mensaje(long minutos) {
        return "Cuenta bloqueada temporalmente por " + ContextoAutenticacion.MAX_INTENTOS
                + " intentos fallidos. Intente nuevamente en " + minutos + " minuto(s).";
    }

    @Override
    public Usuario autenticar(ContextoAutenticacion ctx, String clave) throws ValidacionException, SQLException {
        Usuario u = ctx.getUsuario();
        if (u.getBloqueadoHasta() != null && ctx.getAhora().isBefore(u.getBloqueadoHasta())) {
            long seg = Duration.between(ctx.getAhora(), u.getBloqueadoHasta()).getSeconds();
            long min = Math.min(ContextoAutenticacion.MINUTOS_BLOQUEO, Math.max(1, (seg + 59) / 60));
            ctx.registrarEvento(Evento.INICIO_FALLIDO, "Intento con la cuenta bloqueada");
            throw new ValidacionException(mensaje(min));
        }
        // El bloqueo venció: la cuenta vuelve a estar activa con el contador en cero
        ctx.getUsuarioDAO().reiniciarIntentos(ctx.getConexion(), u.getId());
        u.setIntentosFallidos(0);
        u.setBloqueadoHasta(null);
        ctx.registrarEvento(Evento.CUENTA_DESBLOQUEADA, "Bloqueo de " + ContextoAutenticacion.MINUTOS_BLOQUEO + " min cumplido");
        ctx.cambiarEstado(new EstadoActiva());                     // transición Bloqueada -> Activa
        return ctx.autenticar(clave);
    }

    @Override
    public String getNombre() {
        return "BLOQUEADA";
    }
}
