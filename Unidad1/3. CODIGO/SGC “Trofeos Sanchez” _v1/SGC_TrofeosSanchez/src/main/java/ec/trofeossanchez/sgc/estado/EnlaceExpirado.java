package ec.trofeossanchez.sgc.estado;

/** PATRÓN STATE — Estado concreto: pasaron los 30 minutos de validez (RF-SIS-03 CA-02). */
public class EnlaceExpirado extends EnlaceRechazado {

    public static final String MENSAJE = "El enlace ha expirado, solicite uno nuevo";

    @Override
    protected String mensaje() {
        return MENSAJE;
    }

    @Override
    public String getNombre() {
        return "EXPIRADO";
    }
}
