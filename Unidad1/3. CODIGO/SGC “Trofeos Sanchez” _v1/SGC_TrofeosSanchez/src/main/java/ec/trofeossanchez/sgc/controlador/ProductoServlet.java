package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.Producto;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Módulo Productos: registrar producto (RF-PROD-01) y listado del catálogo. */
@WebServlet(name = "ProductoServlet", urlPatterns = {"/app/productos"})
public class ProductoServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrarListado(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Producto p = new Producto();
        p.setCodigo(req.getParameter("codigo"));
        p.setNombre(req.getParameter("nombre"));
        Integer cat = entero(req.getParameter("categoria"));
        p.setIdCategoria(cat == null ? 0 : cat);
        p.setPrecioUnitario(decimal(req.getParameter("precio")));
        try {
            mediador().productos().registrar(p, usuarioSesion(req));
            flash(req, "ok", "Producto " + p.getCodigo() + " registrado correctamente.");
            redirigir(req, resp, "/app/productos");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", p);
            req.setAttribute("precioIngresado", req.getParameter("precio"));
            mostrarListado(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al registrar el producto", e);
        }
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("productos", mediador().productos().listar());
            if (puedeEditar(req)) {
                req.setAttribute("categorias", mediador().categoriasActivas());
            }
        } catch (SQLException e) {
            throw new ServletException("Error al consultar productos", e);
        }
        mostrar(req, resp, "productos");
    }
}
