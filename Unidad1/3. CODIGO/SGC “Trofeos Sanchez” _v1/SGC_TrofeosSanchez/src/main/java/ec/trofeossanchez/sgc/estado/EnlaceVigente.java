package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.UsuarioServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import java.sql.SQLException;

/**
 * PATRÓN STATE — Estado concreto: enlace dentro de sus 30 minutos y sin usar.
 * Es el único que permite definir la nueva contraseña (RF-SIS-03 CA-03).
 */
public class EnlaceVigente implements EstadoEnlace {

    @Override
    public void abrir(ContextoRestablecimiento contexto) {
        // Vigente: se muestra el formulario
    }

    @Override
    public Usuario restablecer(ContextoRestablecimiento ctx, String claveNueva) throws ValidacionException, SQLException {
        Usuario u = ctx.getUsuario();
        ctx.getUsuarioDAO().cambiarClave(ctx.getConexion(), u.getId(), UsuarioServicio.hash(claveNueva));
        ctx.getTokenDAO().anularPendientes(ctx.getConexion(), u.getId());
        ctx.cambiarEstado(new EnlaceUsado());                     // transición Vigente -> Usado
        return u;
    }

    @Override
    public String getNombre() {
        return "VIGENTE";
    }
}
