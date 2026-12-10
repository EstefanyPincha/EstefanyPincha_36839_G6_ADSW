package ec.trofeossanchez.sgc.servicio;

/** Error de regla de negocio con un mensaje apto para mostrar al usuario. */
public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
