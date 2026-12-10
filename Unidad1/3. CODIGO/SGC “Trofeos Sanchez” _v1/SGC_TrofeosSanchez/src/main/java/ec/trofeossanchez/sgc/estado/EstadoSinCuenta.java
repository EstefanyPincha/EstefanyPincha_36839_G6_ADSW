package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;

/**
 * PATRÓN STATE — Estado concreto: el usuario ingresado no existe.
 * Responde con el mismo mensaje genérico que una clave incorrecta para no
 * revelar qué cuentas existen.
 */
public class EstadoSinCuenta implements EstadoCuenta {

    @Override
    public Usuario autenticar(ContextoAutenticacion ctx, String clave) throws ValidacionException {
        ctx.registrarEvento(Evento.INICIO_FALLIDO, "Usuario no registrado: " + ctx.getLoginIngresado());
        throw new ValidacionException(ContextoAutenticacion.MSG_CREDENCIALES);
    }

    @Override
    public String getNombre() {
        return "SIN_CUENTA";
    }
}
