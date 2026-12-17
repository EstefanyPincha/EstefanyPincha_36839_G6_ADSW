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
import ec.trofeossanchez.sgc.servicio.CorreoServicio;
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
 * PATRÓN MEDIATOR — Mediador concreto.
 * <p>
 * Conoce a todos los colegas (servicios) y coordina sus interacciones. Se crea
 * una sola vez al desplegar la aplicación ({@code InicializadorAplicacion}),
 * que registra los colegas y lo deja en el contexto de la aplicación.
 */
public class MediadorSGCConcreto implements MediadorSGC {

    private AutenticacionServicio autenticacion;
    private RestablecimientoServicio restablecimiento;
    private CorreoServicio correo;
    private UsuarioServicio usuarios;
    private BitacoraServicio bitacora;
    private CategoriaServicio categorias;
    private ProveedorServicio proveedores;
    private ProductoServicio productos;
    private FacturaServicio facturas;
    private PagoServicio pagos;

    // ---------- Registro de colegas ----------
    public void registrar(AutenticacionServicio s) { this.autenticacion = s; }
    public void registrar(RestablecimientoServicio s) { this.restablecimiento = s; }
    public void registrar(CorreoServicio s) { this.correo = s; }
    public void registrar(UsuarioServicio s) { this.usuarios = s; }
    public void registrar(BitacoraServicio s) { this.bitacora = s; }
    public void registrar(CategoriaServicio s) { this.categorias = s; }
    public void registrar(ProveedorServicio s) { this.proveedores = s; }
    public void registrar(ProductoServicio s) { this.productos = s; }
    public void registrar(FacturaServicio s) { this.facturas = s; }
    public void registrar(PagoServicio s) { this.pagos = s; }

    /**
     * Reacción a los eventos de los colegas. Toda acción queda auditada en la
     * bitácora (RNF-07) sin que el colega emisor conozca a la bitácora.
     */
    @Override
    public void notificar(Colega emisor, Evento evento, Usuario actor, String detalle) {
        switch (evento) {
            case CUENTA_BLOQUEADA -> {
                // RF-SIS-01: el quinto intento fallido se audita como intento y como bloqueo
                bitacora.registrar(actor, Evento.INICIO_FALLIDO.getAccion(), "Quinto intento fallido");
                bitacora.registrar(actor, evento.getAccion(), detalle);
            }
            case CLAVE_RESTABLECIDA -> {
                // RF-SIS-03 CA-03: además de auditarse, se confirma el cambio por correo
                bitacora.registrar(actor, evento.getAccion(), detalle);
                correo.enviarConfirmacion(actor);
            }
            default -> bitacora.registrar(actor, evento.getAccion(), detalle);
        }
    }

    @Override
    public void enviarEnlaceRestablecimiento(Usuario destinatario, String token, int minutosValidez) {
        correo.enviarEnlace(destinatario, token, minutosValidez);
    }

    // ---------- Consultas entre colegas ----------
    @Override
    public List<Categoria> categoriasActivas() throws SQLException {
        return categorias.activas();
    }

    @Override
    public List<Categoria> todasLasCategorias() throws SQLException {
        return categorias.todas();
    }

    @Override
    public boolean categoriaActiva(Connection c, int idCategoria) throws SQLException {
        return categorias.estaActiva(c, idCategoria);
    }

    @Override
    public List<Proveedor> proveedoresActivos() throws SQLException {
        return proveedores.activos();
    }

    @Override
    public List<Proveedor> todosLosProveedores() throws SQLException {
        return proveedores.todos();
    }

    @Override
    public boolean proveedorActivo(Connection c, int idProveedor) throws SQLException {
        return proveedores.estaActivo(c, idProveedor);
    }

    @Override
    public int proveedoresDeCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException {
        return proveedores.contarPorCategoria(c, idCategoria, soloActivos);
    }

    @Override
    public List<Producto> productosActivos() throws SQLException {
        return productos.activos();
    }

    @Override
    public boolean productoActivo(Connection c, int idProducto) throws SQLException {
        return productos.estaActivo(c, idProducto);
    }

    @Override
    public int productosDeCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException {
        return productos.contarPorCategoria(c, idCategoria, soloActivos);
    }

    @Override
    public boolean proveedorConSaldoPendiente(Connection c, int idProveedor) throws SQLException {
        return facturas.tieneSaldoPendiente(c, idProveedor);
    }

    @Override
    public boolean productoFacturado(Connection c, int idProducto) throws SQLException {
        return facturas.referenciaProducto(c, idProducto);
    }

    @Override
    public ColeccionFacturas consultarFacturas(FiltroConsulta filtro) throws SQLException {
        return facturas.consultar(filtro);
    }

    @Override
    public ColeccionFacturas facturasPorPagar() throws SQLException {
        return facturas.porPagar();
    }

    @Override
    public Factura saldoFacturaBloqueada(Connection c, int idFactura) throws SQLException {
        return facturas.saldoConBloqueo(c, idFactura);
    }

    @Override
    public int pagosDeFactura(Connection c, int idFactura) throws SQLException {
        return pagos.contarPorFactura(c, idFactura);
    }

    // ---------- Acceso para los controladores ----------
    @Override public AutenticacionServicio autenticacion() { return autenticacion; }
    @Override public RestablecimientoServicio restablecimiento() { return restablecimiento; }
    @Override public UsuarioServicio usuarios() { return usuarios; }
    @Override public BitacoraServicio bitacora() { return bitacora; }
    @Override public CategoriaServicio categorias() { return categorias; }
    @Override public ProveedorServicio proveedores() { return proveedores; }
    @Override public ProductoServicio productos() { return productos; }
    @Override public FacturaServicio facturas() { return facturas; }
    @Override public PagoServicio pagos() { return pagos; }
}
