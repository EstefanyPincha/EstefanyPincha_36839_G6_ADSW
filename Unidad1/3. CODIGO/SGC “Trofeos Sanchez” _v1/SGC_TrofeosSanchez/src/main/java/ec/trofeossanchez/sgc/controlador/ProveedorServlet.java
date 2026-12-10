package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.Proveedor;
import ec.trofeossanchez.sgc.servicio.ProveedorServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Módulo Proveedores: registrar proveedor (RF-PROV-01) y listado. */
@WebServlet(name = "ProveedorServlet", urlPatterns = {"/app/proveedores"})
public class ProveedorServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrarListado(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Proveedor p = new Proveedor();
        p.setRuc(req.getParameter("ruc"));
        p.setRazonSocial(req.getParameter("razonSocial"));
        p.setDireccion(req.getParameter("direccion"));
        p.setCiudad(req.getParameter("ciudad"));
        p.setTelefono(req.getParameter("telefono"));
        Integer cat = entero(req.getParameter("categoria"));
        p.setIdCategoria(cat == null ? 0 : cat);
        try {
            mediador().proveedores().registrar(p, usuarioSesion(req));
            flash(req, "ok", "Proveedor '" + p.getRazonSocial() + "' registrado correctamente.");
            redirigir(req, resp, "/app/proveedores");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", p);
            mostrarListado(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al registrar el proveedor", e);
        }
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("proveedores", mediador().proveedores().todos());
            if (puedeEditar(req)) {
                req.setAttribute("categorias", mediador().categoriasActivas());
                req.setAttribute("ciudades", ProveedorServicio.CIUDADES);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al consultar proveedores", e);
        }
        mostrar(req, resp, "proveedores");
    }
}
