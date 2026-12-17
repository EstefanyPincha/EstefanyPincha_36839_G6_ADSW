package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.iterador.ColeccionProductos;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Producto;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ProductoServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Módulo Productos: registrar, modificar, filtrar, panel de control e
 * inactivar (RF-PROD-01 a RF-PROD-05). El Gerente General solo consulta.
 */
@WebServlet(name = "ProductoServlet", urlPatterns = {"/app/productos"})
public class ProductoServlet extends BaseServlet {

    private static final String RUTA = "/app/productos";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer editar = entero(req.getParameter("editar"));
            if (editar != null && puedeEditar(req)) {
                Producto p = mediador().productos().buscar(editar);
                if (p != null) {
                    req.setAttribute("form", p);
                    req.setAttribute("modoEdicion", true);
                    req.setAttribute("precioIngresado", p.getPrecioUnitario().toPlainString());
                }
            }
            mostrarListado(req, resp, leerFiltro(req));
        } catch (SQLException e) {
            throw new ServletException("Error al consultar productos", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ProductoServicio productos = mediador().productos();
        Usuario actor = usuarioSesion(req);
        String accion = accion(req);
        Producto p = formulario(req);
        try {
            try {
                switch (accion) {
                    case "registrar" -> {
                        productos.registrar(p, actor);
                        flash(req, "ok", "Producto " + p.getCodigo() + " registrado correctamente.");
                    }
                    case "modificar" -> {
                        productos.modificar(p, actor);
                        flash(req, "ok", "Producto " + p.getCodigo() + " modificado correctamente.");
                    }
                    case "inactivar" -> {
                        productos.inactivar(p.getId(), actor);
                        flash(req, "ok", "El producto fue inactivado (baja lógica). Su registro se conserva.");
                    }
                    default -> flash(req, "error", "Acción no válida.");
                }
            } catch (ValidacionException e) {
                if (!esFormulario(accion)) {
                    flash(req, "error", e.getMessage());
                    redirigir(req, resp, RUTA);
                    return;
                }
                req.setAttribute("error", e.getMessage());
                if ("modificar".equals(accion)) {
                    Producto actual = productos.buscar(p.getId());
                    req.setAttribute("modoEdicion", actual != null);
                    p.setCodigo(actual == null ? null : actual.getCodigo()); // el código nunca sale del formulario
                }
                req.setAttribute("form", p);
                req.setAttribute("precioIngresado", req.getParameter("precio"));
                mostrarListado(req, resp, new FiltroConsulta());
                return;
            }
            redirigir(req, resp, RUTA);
        } catch (SQLException e) {
            throw new ServletException("Error al guardar el producto", e);
        }
    }

    private static Producto formulario(HttpServletRequest req) {
        Producto p = new Producto();
        p.setId(id(req));
        p.setCodigo(req.getParameter("codigo"));
        p.setNombre(req.getParameter("nombre"));
        Integer cat = entero(req.getParameter("categoria"));
        p.setIdCategoria(cat == null ? 0 : cat);
        p.setPrecioUnitario(decimal(req.getParameter("precio")));
        return p;
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp, FiltroConsulta f)
            throws SQLException, ServletException, IOException {
        f.setEstado(null); // RF-PROD-03: solo nombre y categoría
        ColeccionProductos productos = mediador().productos().consultar(f);
        req.setAttribute("productos", productos);
        req.setAttribute("resumen", mediador().productos().resumen(productos)); // recorrido con Iterator
        req.setAttribute("filtro", f);
        req.setAttribute("categoriasFiltro", mediador().todasLasCategorias());
        if (puedeEditar(req)) {
            req.setAttribute("categorias", mediador().categoriasActivas());
        }
        mostrar(req, resp, "productos");
    }
}
