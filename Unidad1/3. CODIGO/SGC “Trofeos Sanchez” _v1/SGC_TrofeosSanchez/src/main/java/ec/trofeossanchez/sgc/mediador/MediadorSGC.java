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
import ec.trofeossanchez.sgc.servicio.RestablecimientoServicio;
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

    /** Restablecimiento pide enviar el enlace sin conocer al servicio de correo (RF-SIS-03). */
    void enviarEnlaceRestablecimiento(Usuario destinatario, String token, int minutosValidez);

    // ---------- Consultas entre colegas ----------
    List<Categoria> categoriasActivas() throws SQLException;

    /** Activas e inactivas, para los filtros de Proveedores y Productos (RF-PROV-03, RF-PROD-03). */
    List<Categoria> todasLasCategorias() throws SQLException;

    boolean categoriaActiva(Connection c, int idCategoria) throws SQLException;

    List<Proveedor> proveedoresActivos() throws SQLException;

    List<Proveedor> todosLosProveedores() throws SQLException;

    boolean proveedorActivo(Connection c, int idProveedor) throws SQLException;

    /** Proveedores de una categoría; con {@code soloActivos} no cuenta los inactivos (RF-CAT-05 y 06). */
    int proveedoresDeCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException;

    List<Producto> productosActivos() throws SQLException;

    boolean productoActivo(Connection c, int idProducto) throws SQLException;

    /** Productos de una categoría; con {@code soloActivos} no cuenta los inactivos (RF-CAT-05 y 06). */
    int productosDeCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException;

    /** ¿El proveedor tiene facturas con saldo pendiente? (RF-PROV-05). */
    boolean proveedorConSaldoPendiente(Connection c, int idProveedor) throws SQLException;

    /** ¿El producto aparece en el detalle de alguna factura? (RF-PROD-05). */
    boolean productoFacturado(Connection c, int idProducto) throws SQLException;

    ColeccionFacturas consultarFacturas(FiltroConsulta filtro) throws SQLException;

    ColeccionFacturas facturasPorPagar() throws SQLException;

    Factura saldoFacturaBloqueada(Connection c, int idFactura) throws SQLException;

    int pagosDeFactura(Connection c, int idFactura) throws SQLException;

    // ---------- Acceso para los controladores ----------
    AutenticacionServicio autenticacion();

    RestablecimientoServicio restablecimiento();

    UsuarioServicio usuarios();

    BitacoraServicio bitacora();

    CategoriaServicio categorias();

    ProveedorServicio proveedores();

    ProductoServicio productos();

    FacturaServicio facturas();

    PagoServicio pagos();
}
