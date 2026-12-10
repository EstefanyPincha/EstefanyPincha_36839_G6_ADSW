package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.SQLException;

/**
 * PATRÓN STATE — Estado (interfaz).
 * <p>
 * El inicio de sesión (RF-SIS-01) se comporta distinto según el estado de la
 * cuenta. En lugar de una cadena de {@code if}, cada estado es una clase que
 * resuelve el intento de autenticación y decide la transición al siguiente.
 * <pre>
 *  SinCuenta ── (siempre) ──────────────────────────► rechaza
 *  Activa ──── clave correcta ──────────────────────► sesión iniciada
 *  Activa ──── 5.º intento fallido ─────────────────► Bloqueada (15 min)
 *  Bloqueada ─ pasan los 15 min ────────────────────► Activa
 *  Activa / Bloqueada ─ fecha de finalización ──────► Inactiva
 *  Inactiva ── (siempre) ───────────────────────────► rechaza
 * </pre>
 */
public interface EstadoCuenta {

    /** Intenta autenticar; devuelve el usuario o lanza el mensaje de rechazo. */
    Usuario autenticar(ContextoAutenticacion contexto, String clave) throws ValidacionException, SQLException;

    /** Nombre del estado (para la bitácora y las pruebas). */
    String getNombre();
}
