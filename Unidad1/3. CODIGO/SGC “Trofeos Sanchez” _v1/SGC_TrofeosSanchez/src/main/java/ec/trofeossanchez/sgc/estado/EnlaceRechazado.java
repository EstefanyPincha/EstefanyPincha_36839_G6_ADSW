package ec.trofeossanchez.sgc.estado;

import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;

/** PATRÓN STATE — Base de los estados en los que el enlace ya no permite el cambio. */
abstract class EnlaceRechazado implements EstadoEnlace {

    protected abstract String mensaje();

    @Override
    public void abrir(ContextoRestablecimiento contexto) throws ValidacionException {
        throw new ValidacionException(mensaje());
    }

    @Override
    public Usuario restablecer(ContextoRestablecimiento contexto, String claveNueva) throws ValidacionException {
        throw new ValidacionException(mensaje());
    }
}
