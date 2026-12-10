package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.PagoDAO;
import ec.trofeossanchez.sgc.iterador.ColeccionFacturas;
import ec.trofeossanchez.sgc.iterador.IteradorFacturas;
import ec.trofeossanchez.sgc.iterador.IteradorFiltrado;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Factura;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Pago;
import ec.trofeossanchez.sgc.modelo.ResumenPagos;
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
 * Colega "Pagos": registrar pago (RF-PAG-01), filtrar (RF-PAG-02) y panel
 * (RF-PAG-03). El saldo de la factura y las facturas del panel se piden al
 * mediador: Pagos no conoce al módulo Facturas.
 */
public class PagoServicio extends ServicioBase {

    public static final List<String> FORMAS_PAGO = List.of("Efectivo", "Transferencia", "Cheque");

    private final PagoDAO pagoDAO;
    private final AlmacenArchivos almacen;

    public PagoServicio(MediadorSGC mediador, ConexionBD conexionBD, PagoDAO pagoDAO, AlmacenArchivos almacen) {
        super(mediador, conexionBD);
        this.pagoDAO = pagoDAO;
        this.almacen = almacen;
    }

    public List<Pago> consultar(FiltroConsulta f) throws SQLException {
        return pagoDAO.listar(f);
    }

    /**
     * RF-PAG-03: total pagado, total pendiente y pagos vencidos de las filas
     * filtradas. Las facturas se obtienen del mediador y se recorren con un
     * iterador que solo entrega las que aparecen en el listado.
     */
    public ResumenPagos resumen(List<Pago> pagos, FiltroConsulta filtro) throws SQLException {
        ResumenPagos r = new ResumenPagos();
        Set<Integer> idsFacturas = new HashSet<>();
        for (Pago p : pagos) {
            idsFacturas.add(p.getIdFactura());
            if (p.getIdPago() != null) {
                r.sumarPago(p.getMonto());
            }
        }
        FiltroConsulta delProveedor = new FiltroConsulta();
        delProveedor.setIdProveedor(filtro.getIdProveedor());
        ColeccionFacturas facturas = mediador.consultarFacturas(delProveedor);
        IteradorFacturas it = new IteradorFiltrado(facturas.crearIterador(), f -> idsFacturas.contains(f.getId()));
        while (it.tieneSiguiente()) {
            r.sumarFactura(it.siguiente());
        }
        return r;
    }

    public ColeccionFacturas facturasPorPagar() throws SQLException {
        return mediador.facturasPorPagar();
    }

    public int contarPorFactura(Connection c, int idFactura) throws SQLException {
        return pagoDAO.contarPorFactura(c, idFactura);
    }

    public Path archivoEvidencia(int idPago) throws SQLException {
        return almacen.resolver(pagoDAO.rutaEvidencia(idPago));
    }

    public int registrar(Pago p, ArchivoAdjunto evidencia, Usuario actor) throws ValidacionException, SQLException {
        if (p.getIdFactura() <= 0 || p.getMonto() == null || p.getFechaPago() == null || Validador.vacio(p.getFormaPago())) {
            throw new ValidacionException("Complete los campos obligatorios: factura, monto a pagar, fecha de pago y forma de pago.");
        }
        if (!FORMAS_PAGO.contains(p.getFormaPago())) {
            throw new ValidacionException("Seleccione una forma de pago de la lista (Efectivo, Transferencia o Cheque).");
        }
        if (!Validador.montoValido(p.getMonto())) {
            throw new ValidacionException("El monto a pagar debe ser mayor a 0 y tener hasta 2 decimales.");
        }
        if (p.getFechaPago().isAfter(LocalDate.now())) {
            throw new ValidacionException("Fecha inválida: la fecha de pago no puede ser futura.");
        }
        // Campos opcionales según la forma de pago (CA-06)
        if (!"Transferencia".equals(p.getFormaPago())) {
            p.setNumTransferencia(null);
        }
        if (!"Cheque".equals(p.getFormaPago())) {
            p.setNumDocumento(null);
            p.setNumCheque(null);
        }
        if (evidencia != null && !evidencia.vacio()) {
            if (evidencia.extension() == null) {
                throw new ValidacionException("La evidencia debe ser un archivo PDF, PNG o JPG.");
            }
            if (evidencia.datos().length > AlmacenArchivos.TAMANIO_MAXIMO) {
                throw new ValidacionException("La evidencia supera el tamaño máximo de 5 MB.");
            }
        }
        String ruta = evidencia == null || evidencia.vacio() ? null
                : almacen.guardar("pagos", "PAG_F" + p.getIdFactura(), evidencia);
        Factura[] factura = new Factura[1];
        try {
            int id = enTransaccion(c -> {
                Factura fa = mediador.saldoFacturaBloqueada(c, p.getIdFactura());
                if (fa == null) {
                    throw new ValidacionException("La factura seleccionada no existe.");
                }
                if (fa.getSaldo().signum() <= 0) {
                    throw new ValidacionException("La factura " + fa.getNumero() + " ya está pagada.");
                }
                if (p.getMonto().compareTo(fa.getSaldo()) > 0) {
                    throw new ValidacionException("El monto excede el saldo pendiente");
                }
                int nuevo = pagoDAO.insertar(c, p);
                if (ruta != null) {
                    pagoDAO.actualizarEvidencia(c, nuevo, ruta);
                }
                factura[0] = fa;
                return nuevo;
            });
            p.setIdPago(id);
        } catch (ValidacionException | SQLException | RuntimeException e) {
            almacen.eliminar(ruta);
            throw e;
        }
        BigDecimal nuevoSaldo = factura[0].getSaldo().subtract(p.getMonto());
        notificar(Evento.PAGO_REGISTRADO, actor, "Factura " + factura[0].getNumero() + " · " + Formato.moneda(p.getMonto())
                + " · " + p.getFormaPago() + " · saldo " + Formato.moneda(nuevoSaldo));
        return p.getIdPago();
    }
}
