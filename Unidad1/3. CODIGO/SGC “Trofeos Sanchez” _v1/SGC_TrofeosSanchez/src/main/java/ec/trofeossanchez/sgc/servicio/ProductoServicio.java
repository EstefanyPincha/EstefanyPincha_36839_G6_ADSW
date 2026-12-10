package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.ProductoDAO;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Producto;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Colega "Productos": registrar producto del catálogo (RF-PROD-01). */
public class ProductoServicio extends ServicioBase {

    private final ProductoDAO productoDAO;

    public ProductoServicio(MediadorSGC mediador, ConexionBD conexionBD, ProductoDAO productoDAO) {
        super(mediador, conexionBD);
        this.productoDAO = productoDAO;
    }

    public List<Producto> listar() throws SQLException {
        return productoDAO.listar(new FiltroConsulta());
    }

    public List<Producto> activos() throws SQLException {
        return productoDAO.listarActivos();
    }

    public boolean estaActivo(Connection c, int id) throws SQLException {
        return productoDAO.estaActivo(c, id);
    }

    public void registrar(Producto p, Usuario actor) throws ValidacionException, SQLException {
        p.setNombre(Validador.limpiar(p.getNombre()));
        p.setCodigo(p.getCodigo() == null ? null : p.getCodigo().trim().toUpperCase());
        if (Validador.vacio(p.getNombre()) || Validador.vacio(p.getCodigo()) || p.getIdCategoria() <= 0
                || p.getPrecioUnitario() == null) {
            throw new ValidacionException("Complete los campos obligatorios: nombre, código, categoría y precio unitario.");
        }
        if (!Validador.codigoProductoValido(p.getCodigo())) {
            throw new ValidacionException("Formato de código inválido: use AAA-NNNNN (3 letras, guion y 5 dígitos).");
        }
        if (!Validador.montoValido(p.getPrecioUnitario())) {
            throw new ValidacionException("El precio unitario debe ser mayor a 0 y tener hasta 2 decimales.");
        }
        if (p.getNombre().length() > 120) {
            throw new ValidacionException("El nombre del producto admite hasta 120 caracteres.");
        }
        enTransaccion(c -> {
            if (productoDAO.existeCodigo(c, p.getCodigo())) {
                throw new ValidacionException("El código de producto ya existe.");
            }
            if (!mediador.categoriaActiva(c, p.getIdCategoria())) {
                throw new ValidacionException("Seleccione una categoría activa.");
            }
            p.setId(productoDAO.insertar(c, p));
            return null;
        });
        notificar(Evento.PRODUCTO_REGISTRADO, actor, p.getCodigo() + " · " + p.getNombre());
    }
}
