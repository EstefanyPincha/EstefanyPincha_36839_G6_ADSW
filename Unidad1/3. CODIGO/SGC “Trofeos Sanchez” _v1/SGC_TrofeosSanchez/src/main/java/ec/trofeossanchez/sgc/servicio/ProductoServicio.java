package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.ProductoDAO;
import ec.trofeossanchez.sgc.iterador.ColeccionProductos;
import ec.trofeossanchez.sgc.iterador.ResumenProductos;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Producto;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Colega "Productos": registrar, modificar, filtrar, panel de control e
 * inactivar (RF-PROD-01 a RF-PROD-05).
 * <ul>
 *   <li><b>Iterator</b>: el panel se calcula recorriendo {@link ColeccionProductos}.</li>
 *   <li><b>Mediator</b>: consulta al mediador las categorías activas y si el
 *       producto está en alguna factura; no conoce a esos módulos.</li>
 * </ul>
 */
public class ProductoServicio extends ServicioBase {

    public static final String MSG_BLOQUEO_INACTIVAR =
            "No se puede inactivar un producto con facturas asociadas";
    private static final String MSG_OBLIGATORIOS =
            "Complete los campos obligatorios: nombre, código, categoría y precio unitario.";

    private final ProductoDAO productoDAO;

    public ProductoServicio(MediadorSGC mediador, ConexionBD conexionBD, ProductoDAO productoDAO) {
        super(mediador, conexionBD);
        this.productoDAO = productoDAO;
    }

    /** RF-PROD-03: filtros por nombre (parcial) y categoría. */
    public ColeccionProductos consultar(FiltroConsulta filtro) throws SQLException {
        return new ColeccionProductos(productoDAO.listar(filtro));
    }

    /** RF-PROD-04: total de productos filtrados, agrupados por categoría. */
    public ResumenProductos resumen(ColeccionProductos coleccion) {
        return ResumenProductos.calcular(coleccion.crearIterador());
    }

    public Producto buscar(int id) throws SQLException {
        return productoDAO.buscarPorId(id);
    }

    public int contarPorCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException {
        return productoDAO.contarPorCategoria(c, idCategoria, soloActivos);
    }

    public List<Producto> activos() throws SQLException {
        return productoDAO.listarActivos();
    }

    public boolean estaActivo(Connection c, int id) throws SQLException {
        return productoDAO.estaActivo(c, id);
    }

    public void registrar(Producto p, Usuario actor) throws ValidacionException, SQLException {
        p.setCodigo(p.getCodigo() == null ? null : p.getCodigo().trim().toUpperCase());
        if (Validador.vacio(p.getCodigo())) {
            throw new ValidacionException(MSG_OBLIGATORIOS);
        }
        exigirCompletos(p);
        if (!Validador.codigoProductoValido(p.getCodigo())) {
            throw new ValidacionException("Formato de código inválido: use AAA-NNNNN (3 letras, guion y 5 dígitos).");
        }
        validarEditables(p);
        enTransaccion(c -> {
            if (productoDAO.existeCodigo(c, p.getCodigo())) {
                throw new ValidacionException("El código de producto ya existe.");
            }
            exigirCategoriaActiva(c, p);
            p.setId(productoDAO.insertar(c, p));
            return null;
        });
        notificar(Evento.PRODUCTO_REGISTRADO, actor, p.getCodigo() + " · " + p.getNombre());
    }

    /** RF-PROD-02: modifica nombre, categoría y precio; el código se conserva aunque el formulario envíe otro. */
    public void modificar(Producto p, Usuario actor) throws ValidacionException, SQLException {
        exigirCompletos(p);
        validarEditables(p);
        enTransaccion(c -> {
            p.setCodigo(existente(c, p.getId()).getCodigo());
            exigirCategoriaActiva(c, p);
            productoDAO.actualizar(c, p);
            return null;
        });
        notificar(Evento.PRODUCTO_MODIFICADO, actor, p.getCodigo() + " · " + p.getNombre()
                + " · " + p.getPrecioTexto());
    }

    /** RF-PROD-05: baja lógica, solo si ninguna factura lo usa. */
    public void inactivar(int id, Usuario actor) throws ValidacionException, SQLException {
        Producto p = enTransaccion(c -> {
            Producto actual = existente(c, id);
            if (!actual.isActivo()) {
                throw new ValidacionException("El producto ya se encuentra inactivo.");
            }
            if (mediador.productoFacturado(c, id)) {
                throw new ValidacionException(MSG_BLOQUEO_INACTIVAR);
            }
            productoDAO.inactivar(c, id);
            return actual;
        });
        notificar(Evento.PRODUCTO_INACTIVADO, actor, p.getCodigo() + " · " + p.getNombre());
    }

    // ------------------------------------------------------------ Validaciones (registro y modificación)

    private static void exigirCompletos(Producto p) throws ValidacionException {
        p.setNombre(Validador.limpiar(p.getNombre()));
        if (Validador.vacio(p.getNombre()) || p.getIdCategoria() <= 0 || p.getPrecioUnitario() == null) {
            throw new ValidacionException(MSG_OBLIGATORIOS);
        }
    }

    private static void validarEditables(Producto p) throws ValidacionException {
        if (!Validador.montoValido(p.getPrecioUnitario())) {
            throw new ValidacionException("El precio unitario debe ser mayor a 0 y tener hasta 2 decimales.");
        }
        if (p.getNombre().length() > 120) {
            throw new ValidacionException("El nombre del producto admite hasta 120 caracteres.");
        }
    }

    private void exigirCategoriaActiva(Connection c, Producto p) throws ValidacionException, SQLException {
        if (!mediador.categoriaActiva(c, p.getIdCategoria())) {
            throw new ValidacionException("Seleccione una categoría activa.");
        }
    }

    private Producto existente(Connection c, int id) throws ValidacionException, SQLException {
        Producto p = productoDAO.buscarPorId(c, id);
        if (p == null) {
            throw new ValidacionException("El producto no existe.");
        }
        return p;
    }
}
