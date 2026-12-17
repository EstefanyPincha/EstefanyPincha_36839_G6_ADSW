package ec.trofeossanchez.sgc.estado;

/** PATRÓN STATE — Estado concreto: el token no corresponde a ningún enlace generado (o la cuenta está inactiva). */
public class EnlaceInexistente extends EnlaceRechazado {

    public static final String MENSAJE = "El enlace no es válido, solicite uno nuevo";

    @Override
    protected String mensaje() {
        return MENSAJE;
    }

    @Override
    public String getNombre() {
        return "INEXISTENTE";
    }
}
