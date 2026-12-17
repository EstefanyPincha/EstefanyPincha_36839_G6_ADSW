package ec.trofeossanchez.sgc.estado;

/** PATRÓN STATE — Estado concreto: el enlace ya cambió la contraseña o se solicitó otro después. */
public class EnlaceUsado extends EnlaceRechazado {

    public static final String MENSAJE = "El enlace ya fue utilizado o reemplazado por otro, solicite uno nuevo";

    @Override
    protected String mensaje() {
        return MENSAJE;
    }

    @Override
    public String getNombre() {
        return "USADO";
    }
}
