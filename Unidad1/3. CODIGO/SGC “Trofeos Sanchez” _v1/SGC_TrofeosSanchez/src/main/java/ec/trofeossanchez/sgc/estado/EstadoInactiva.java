package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.SQLException;

/**
 * PATRÓN STATE — Estado concreto: cuenta inactiva (baja lógica o fecha de
 * finalización cumplida, RF-SIS-05). Nunca permite el ingreso. Si la cuenta
 * seguía marcada como activa pero su fecha de finalización ya llegó, se
 * inactiva en este momento.
 * <p>
 * El mensaje de cuenta inactiva solo se muestra si la clave es correcta; con
 * una clave incorrecta se responde con el mensaje genérico.
 */
public class EstadoInactiva implements EstadoCuenta {

    @Override
    public Usuario autenticar(ContextoAutenticacion ctx, String clave) throws ValidacionException, SQLException {
        Usuario u = ctx.getUsuario();
        if (u.isActivo()) {
            ctx.getUsuarioDAO().cambiarEstado(ctx.getConexion(), u.getId(), false);
            u.setActivo(false);
        }
        if (!ctx.claveCorrecta(clave)) {
            ctx.registrarEvento(Evento.INICIO_FALLIDO, "Contraseña incorrecta (cuenta inactiva)");
            throw new ValidacionException(ContextoAutenticacion.MSG_CREDENCIALES);
        }
        ctx.registrarEvento(Evento.INICIO_FALLIDO, "Cuenta inactiva");
        throw new ValidacionException(ContextoAutenticacion.MSG_INACTIVA);
    }

    @Override
    public String getNombre() {
        return "INACTIVA";
    }
}
