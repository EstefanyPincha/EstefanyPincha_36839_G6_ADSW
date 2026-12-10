package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * PATRÓN STATE — Estado concreto: cuenta activa.
 * <ul>
 *   <li>Clave correcta: reinicia el contador y permite el ingreso.</li>
 *   <li>Clave incorrecta: suma un intento; al quinto pasa a {@link EstadoBloqueada}
 *       durante 15 minutos (RF-SIS-01).</li>
 * </ul>
 */
public class EstadoActiva implements EstadoCuenta {

    @Override
    public Usuario autenticar(ContextoAutenticacion ctx, String clave) throws ValidacionException, SQLException {
        Usuario u = ctx.getUsuario();
        if (ctx.claveCorrecta(clave)) {
            if (u.getIntentosFallidos() > 0 || u.getBloqueadoHasta() != null) {
                ctx.getUsuarioDAO().reiniciarIntentos(ctx.getConexion(), u.getId());
                u.setIntentosFallidos(0);
                u.setBloqueadoHasta(null);
            }
            ctx.registrarEvento(Evento.INICIO_SESION, "Rol " + u.getRol().getNombre());
            return u;
        }

        int intentos = u.getIntentosFallidos() + 1;
        if (intentos >= ContextoAutenticacion.MAX_INTENTOS) {
            LocalDateTime hasta = ctx.getAhora().plusMinutes(ContextoAutenticacion.MINUTOS_BLOQUEO);
            ctx.getUsuarioDAO().registrarIntentoFallido(ctx.getConexion(), u.getId(), intentos, hasta);
            u.setIntentosFallidos(intentos);
            u.setBloqueadoHasta(hasta);
            ctx.registrarEvento(Evento.CUENTA_BLOQUEADA,
                    "Bloqueada " + ContextoAutenticacion.MINUTOS_BLOQUEO + " min por " + intentos + " intentos fallidos");
            ctx.cambiarEstado(new EstadoBloqueada());               // transición Activa -> Bloqueada
            throw new ValidacionException(EstadoBloqueada.mensaje(ContextoAutenticacion.MINUTOS_BLOQUEO));
        }
        ctx.getUsuarioDAO().registrarIntentoFallido(ctx.getConexion(), u.getId(), intentos, null);
        u.setIntentosFallidos(intentos);
        ctx.registrarEvento(Evento.INICIO_FALLIDO,
                "Contraseña incorrecta (intento " + intentos + " de " + ContextoAutenticacion.MAX_INTENTOS + ")");
        throw new ValidacionException(ContextoAutenticacion.MSG_CREDENCIALES);
    }

    @Override
    public String getNombre() {
        return "ACTIVA";
    }
}
