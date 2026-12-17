package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.FacturaDAO;
import ec.trofeossanchez.sgc.iterador.ColeccionFacturas;
import ec.trofeossanchez.sgc.iterador.ResumenFacturas;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.DetalleFactura;
import ec.trofeossanchez.sgc.modelo.Factura;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.util.AlmacenArchivos;
import ec.trofeossanchez.sgc.util.ArchivoAdjunto;
import ec.trofeossanchez.sgc.util.Formato;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Colega "Facturas": registrar (RF-FAC-01), modificar (RF-FAC-02), filtrar
 * (RF-FAC-03) y panel de control (RF-FAC-04).
 * <ul>
 *   <li><b>Iterator</b>: las consultas devuelven una {@link ColeccionFacturas};
 *       el filtro por estado y las métricas del panel se obtienen recorriéndola
 *       con iteradores.</li>
 *   <li><b>Mediator</b>: para validar proveedor, productos y pagos registrados
 *       consulta al mediador; nunca usa directamente los servicios de
 *       Proveedores, Productos o Pagos.</li>
 * </ul>
 */
public class FacturaServicio extends ServicioBase {

    public static final List<String> ESTADOS = List.of("Pendiente", "Parcial", "Pagada");
    /** Rango permitido de la fecha de emisión: hasta 30 días antes de hoy (RF-FAC-01). */
    public static final int DIAS_ATRAS_PERMITIDOS = 30;
    public static final String MSG_BLOQUEO_PAGOS =
            "No se puede modificar el monto total ni el proveedor de una factura con pagos registrados";

    private final FacturaDAO facturaDAO;
    private final AlmacenArchivos almacen;

    public FacturaServicio(MediadorSGC mediador, ConexionBD conexionBD, FacturaDAO facturaDAO, AlmacenArchivos almacen) {
        super(mediador, conexionBD);
        this.facturaDAO = facturaDAO;
        this.almacen = almacen;
    }

    // ------------------------------------------------------------ Consultas

    /**
     * RF-FAC-03: rango de fechas y proveedor se resuelven en la BD; el estado se
     * filtra recorriendo la colección con el iterador por estado.
     */
    public ColeccionFacturas consultar(FiltroConsulta f) throws SQLException {
        ColeccionFacturas todas = new ColeccionFacturas(facturaDAO.listar(f));
        if (f.getEstado() != null && ESTADOS.contains(f.getEstado())) {
            return ColeccionFacturas.desde(todas.crearIteradorPorEstado(f.getEstado()));
        }
        return todas;
    }

    /** RF-FAC-04: métricas calculadas con el iterador de la colección. */
    public ResumenFacturas resumen(ColeccionFacturas coleccion) {
        return ResumenFacturas.calcular(coleccion.crearIterador());
    }

    /** Facturas con saldo pendiente (para el formulario de pago). */
    public ColeccionFacturas porPagar() throws SQLException {
        ColeccionFacturas todas = new ColeccionFacturas(facturaDAO.listar(new FiltroConsulta()));
        return ColeccionFacturas.desde(todas.crearIteradorConSaldo());
    }

    public Factura buscar(int id) throws SQLException {
        return facturaDAO.buscarConDetalle(id);
    }

    public Path archivoPdf(int id) throws SQLException {
        return almacen.resolver(facturaDAO.rutaPdf(id));
    }

    /** Usado por el mediador cuando Pagos necesita el saldo dentro de su transacción. */
    public Factura saldoConBloqueo(Connection c, int idFactura) throws SQLException {
        return facturaDAO.saldoConBloqueo(c, idFactura);
    }

    /** Usado por el mediador al inactivar un proveedor (RF-PROV-05): recorre sus facturas con saldo. */
    public boolean tieneSaldoPendiente(Connection c, int idProveedor) throws SQLException {
        FiltroConsulta delProveedor = new FiltroConsulta();
        delProveedor.setIdProveedor(idProveedor);
        return new ColeccionFacturas(facturaDAO.listar(c, delProveedor)).crearIteradorConSaldo().tieneSiguiente();
    }

    /** Usado por el mediador al inactivar un producto (RF-PROD-05). */
    public boolean referenciaProducto(Connection c, int idProducto) throws SQLException {
        return facturaDAO.existeProducto(c, idProducto);
    }

    // ------------------------------------------------------------ Registro

    public int registrar(Factura f, ArchivoAdjunto pdf, Usuario actor) throws ValidacionException, SQLException {
        validarCampos(f, pdf, true);
        String ruta = guardarPdf(pdf, f.getNumero());
        try {
            int id = enTransaccion(c -> {
                validarReferencias(c, f);
                if (facturaDAO.existeNumero(c, f.getNumero(), f.getIdProveedor(), 0)) {
                    throw new ValidacionException("Esta factura ya fue registrada para este proveedor");
                }
                int nuevo = facturaDAO.insertar(c, f);
                facturaDAO.guardarDetalles(c, nuevo, f.getDetalles());
                if (ruta != null) {
                    facturaDAO.actualizarPdf(c, nuevo, ruta);
                }
                return nuevo;
            });
            f.setId(id);
        } catch (ValidacionException | SQLException | RuntimeException e) {
            almacen.eliminar(ruta);
            throw e;
        }
        notificar(Evento.FACTURA_REGISTRADA, actor, f.getNumero() + " · total " + Formato.moneda(f.getTotal())
                + (ruta != null ? " · con PDF" : ""));
        return f.getId();
    }

    public void modificar(Factura f, ArchivoAdjunto pdf, Usuario actor) throws ValidacionException, SQLException {
        validarCampos(f, pdf, false);
        String ruta = guardarPdf(pdf, f.getNumero());
        try {
            enTransaccion(c -> {
                Factura actual = facturaDAO.saldoConBloqueo(c, f.getId());
                if (actual == null) {
                    throw new ValidacionException("La factura que intenta modificar no existe.");
                }
                // La fecha solo se valida contra el rango si se cambió (RF-FAC-02 CA-04)
                if (!f.getFechaEmision().equals(actual.getFechaEmision())) {
                    validarRangoFecha(f.getFechaEmision());
                }
                if (mediador.pagosDeFactura(c, f.getId()) > 0
                        && (f.getIdProveedor() != actual.getIdProveedor()
                            || f.getTotal().compareTo(actual.getTotal()) != 0)) {
                    throw new ValidacionException(MSG_BLOQUEO_PAGOS);
                }
                validarReferencias(c, f);
                if (facturaDAO.existeNumero(c, f.getNumero(), f.getIdProveedor(), f.getId())) {
                    throw new ValidacionException("Esta factura ya fue registrada para este proveedor");
                }
                facturaDAO.actualizar(c, f);
                facturaDAO.guardarDetalles(c, f.getId(), f.getDetalles());
                if (ruta != null) {
                    facturaDAO.actualizarPdf(c, f.getId(), ruta);
                }
                return null;
            });
        } catch (ValidacionException | SQLException | RuntimeException e) {
            almacen.eliminar(ruta);
            throw e;
        }
        notificar(Evento.FACTURA_MODIFICADA, actor, f.getNumero() + " · total " + Formato.moneda(f.getTotal()));
    }

    // ------------------------------------------------------------ Validaciones

    private void validarCampos(Factura f, ArchivoAdjunto pdf, boolean nuevo) throws ValidacionException {
        f.setNumero(Validador.limpiar(f.getNumero()));
        if (Validador.vacio(f.getNumero())) {
            throw new ValidacionException("Falta el número de factura.");
        }
        if (f.getFechaEmision() == null) {
            throw new ValidacionException("Falta la fecha de emisión.");
        }
        if (f.getIdProveedor() <= 0) {
            throw new ValidacionException("Falta seleccionar el proveedor.");
        }
        if (f.getDetalles().isEmpty()) {
            throw new ValidacionException("Falta el detalle: agregue al menos un ítem (producto, cantidad y precio).");
        }
        if (!Validador.numeroFacturaValido(f.getNumero())) {
            throw new ValidacionException("Formato inválido del número de factura: use NNN-NNN-NNNNNNNNN (ej. 025-020-000388951).");
        }
        if (nuevo) {
            validarRangoFecha(f.getFechaEmision());
        }
        if (f.getFechaVencimiento() != null && f.getFechaVencimiento().isBefore(f.getFechaEmision())) {
            throw new ValidacionException("La fecha de vencimiento no puede ser anterior a la fecha de emisión.");
        }
        BigDecimal total = BigDecimal.ZERO;
        int linea = 0;
        for (DetalleFactura d : f.getDetalles()) {
            linea++;
            if (d.getIdProducto() <= 0) {
                throw new ValidacionException("Ítem " + linea + ": seleccione un producto del catálogo.");
            }
            if (d.getCantidad() <= 0) {
                throw new ValidacionException("Ítem " + linea + ": la cantidad debe ser un entero mayor a 0.");
            }
            if (!Validador.montoValido(d.getPrecioUnitario())) {
                throw new ValidacionException("Ítem " + linea + ": el precio unitario debe ser mayor a 0 y tener hasta 2 decimales.");
            }
            total = total.add(d.getSubtotal());
        }
        f.setTotal(total); // el total siempre se calcula a partir de los ítems
        if (pdf != null && !pdf.vacio()) {
            if (!pdf.esPdf()) {
                throw new ValidacionException("El archivo adjunto de la factura debe ser un PDF.");
            }
            if (pdf.datos().length > AlmacenArchivos.TAMANIO_MAXIMO) {
                throw new ValidacionException("El PDF supera el tamaño máximo de 5 MB.");
            }
        }
    }

    private static void validarRangoFecha(LocalDate fecha) throws ValidacionException {
        LocalDate hoy = LocalDate.now();
        if (fecha.isAfter(hoy) || fecha.isBefore(hoy.minusDays(DIAS_ATRAS_PERMITIDOS))) {
            throw new ValidacionException("Fecha fuera de rango: la fecha de emisión debe estar entre "
                    + Formato.fecha(hoy.minusDays(DIAS_ATRAS_PERMITIDOS)) + " y " + Formato.fecha(hoy) + ".");
        }
    }

    /** Proveedor y productos deben estar activos: se consulta al mediador. */
    private void validarReferencias(Connection c, Factura f) throws ValidacionException, SQLException {
        if (!mediador.proveedorActivo(c, f.getIdProveedor())) {
            throw new ValidacionException("Seleccione un proveedor activo.");
        }
        Set<Integer> revisados = new HashSet<>();
        for (DetalleFactura d : f.getDetalles()) {
            if (revisados.add(d.getIdProducto()) && !mediador.productoActivo(c, d.getIdProducto())) {
                throw new ValidacionException("El producto del detalle debe existir en el catálogo de productos activos.");
            }
        }
    }

    private String guardarPdf(ArchivoAdjunto pdf, String numero) {
        if (pdf == null || pdf.vacio()) {
            return null;
        }
        return almacen.guardar("facturas", "FAC_" + numero.replace("-", ""), pdf);
    }
}
