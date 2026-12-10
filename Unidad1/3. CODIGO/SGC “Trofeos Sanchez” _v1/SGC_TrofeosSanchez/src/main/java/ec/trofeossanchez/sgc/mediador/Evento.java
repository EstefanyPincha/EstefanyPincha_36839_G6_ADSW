package ec.trofeossanchez.sgc.mediador;

/**
 * Eventos que los colegas comunican al mediador. Cada uno tiene el código de
 * acción con el que queda registrado en la bitácora de auditoría (RNF-07).
 */
public enum Evento {
    INICIO_SESION("INICIO_SESION"),
    INICIO_FALLIDO("LOGIN_FALLIDO"),
    CUENTA_BLOQUEADA("CUENTA_BLOQUEADA"),
    CUENTA_DESBLOQUEADA("CUENTA_DESBLOQUEADA"),
    CIERRE_SESION("CIERRE_SESION"),
    ACCESO_DENEGADO("ACCESO_DENEGADO"),
    USUARIO_CREADO("USUARIO_CREADO"),
    USUARIO_MODIFICADO("USUARIO_MODIFICADO"),
    USUARIO_INACTIVADO("USUARIO_INACTIVADO"),
    CATEGORIA_REGISTRADA("CATEGORIA_REGISTRADA"),
    PROVEEDOR_REGISTRADO("PROVEEDOR_REGISTRADO"),
    PRODUCTO_REGISTRADO("PRODUCTO_REGISTRADO"),
    FACTURA_REGISTRADA("FACTURA_REGISTRADA"),
    FACTURA_MODIFICADA("FACTURA_MODIFICADA"),
    PAGO_REGISTRADO("PAGO_REGISTRADO");

    private final String accion;

    Evento(String accion) {
        this.accion = accion;
    }

    public String getAccion() {
        return accion;
    }
}
