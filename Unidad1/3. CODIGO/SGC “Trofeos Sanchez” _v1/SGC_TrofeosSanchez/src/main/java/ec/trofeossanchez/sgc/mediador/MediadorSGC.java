package ec.trofeossanchez.sgc.mediador;

import ec.trofeossanchez.sgc.iterador.ColeccionFacturas;
import ec.trofeossanchez.sgc.modelo.Categoria;
import ec.trofeossanchez.sgc.modelo.Factura;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Producto;
import ec.trofeossanchez.sgc.modelo.Proveedor;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.AutenticacionServicio;
import ec.trofeossanchez.sgc.servicio.BitacoraServicio;
import ec.trofeossanchez.sgc.servicio.CategoriaServicio;
import ec.trofeossanchez.sgc.servicio.FacturaServicio;
import ec.trofeossanchez.sgc.servicio.PagoServicio;
import ec.trofeossanchez.sgc.servicio.ProductoServicio;
import ec.trofeossanchez.sgc.servicio.ProveedorServicio;
import ec.trofeossanchez.sgc.servicio.UsuarioServicio;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * PATRÓN MEDIATOR — Mediador (interfaz).
 * <p>
 * Centraliza la comunicación entre los módulos del SGC para que queden
 * desacoplados: Facturas no conoce a Pagos ni a Proveedores, Pagos no conoce a
 * Facturas, y ninguno conoce a la Bitácora. Todos hablan solo con el mediador.
 * <ul>
 *   <li><b>Notificaciones</b>: un colega avisa un evento (p. ej. pago
 *       registrado) y el mediador lo reenvía a quien corresponda (bitácora).</li>
 *   <li><b>Consultas entre módulos</b>: un colega pide un dato de otro
 *       módulo (p. ej. Pagos pide el saldo de una factura).</li>
 *   <li><b>Punto de acceso</b>: los controladores obtienen los servicios del
 *       mediador, sin crearlos ellos mismos.</li>
 * </ul>
 */
public interface MediadorSGC {

    // ---------- Notificaciones ----------
    void notificar(Colega emisor, Evento evento, Usuario actor, String detalle);

    // ---------- Consultas entre colegas ----------
    List<Categoria> categoriasActivas() throws SQLException;

    boolean categoriaActiva(Connection c, int idCategoria) throws SQLException;

    List<Proveedor> proveedoresActivos() throws SQLException;

    List<Proveedor> todosLosProveedores() throws SQLException;

    boolean proveedorActivo(Connection c, int idProveedor) throws SQLException;

    List<Producto> productosActivos() throws SQLException;

    boolean productoActivo(Connection c, int idProducto) throws SQLException;

    ColeccionFacturas consultarFacturas(FiltroConsulta filtro) throws SQLException;

    ColeccionFacturas facturasPorPagar() throws SQLException;

    Factura saldoFacturaBloqueada(Connection c, int idFactura) throws SQLException;

    int pagosDeFactura(Connection c, int idFactura) throws SQLException;

    // ---------- Acceso para los controladores ----------
    AutenticacionServicio autenticacion();

    UsuarioServicio usuarios();

    BitacoraServicio bitacora();

    CategoriaServicio categorias();

    ProveedorServicio proveedores();

    ProductoServicio productos();

    FacturaServicio facturas();

    PagoServicio pagos();
}
