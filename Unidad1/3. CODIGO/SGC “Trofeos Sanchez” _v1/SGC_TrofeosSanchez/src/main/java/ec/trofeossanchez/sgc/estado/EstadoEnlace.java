package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.SQLException;

/**
 * PATRÓN STATE — Estado (interfaz) del enlace de restablecimiento (RF-SIS-03).
 * <pre>
 *  Vigente ──── nueva contraseña guardada ──► Usado
 *  Vigente ──── pasan 30 minutos ───────────► Expirado
 *  Vigente ──── se solicita otro enlace ────► Usado (anulado)
 *  Usado / Expirado / Inexistente ──────────► siempre rechaza
 * </pre>
 */
public interface EstadoEnlace {

    /** Comprueba que el enlace se pueda abrir; si no, lanza el mensaje de rechazo. */
    void abrir(ContextoRestablecimiento contexto) throws ValidacionException;

    /** Cambia la contraseña de la cuenta y la devuelve, o lanza el mensaje de rechazo. */
    Usuario restablecer(ContextoRestablecimiento contexto, String claveNueva) throws ValidacionException, SQLException;

    String getNombre();
}
