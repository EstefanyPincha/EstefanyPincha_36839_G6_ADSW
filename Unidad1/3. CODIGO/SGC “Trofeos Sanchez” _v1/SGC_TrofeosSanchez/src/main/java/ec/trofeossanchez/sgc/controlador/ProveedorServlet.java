package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.iterador.ColeccionProveedores;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Proveedor;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ProveedorServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Módulo Proveedores: registrar, modificar, filtrar, panel de control e
 * inactivar (RF-PROV-01 a RF-PROV-05). El Gerente General solo consulta.
 */
@WebServlet(name = "ProveedorServlet", urlPatterns = {"/app/proveedores"})
public class ProveedorServlet extends BaseServlet {

    private static final String RUTA = "/app/proveedores";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer editar = entero(req.getParameter("editar"));
            if (editar != null && puedeEditar(req)) {
                Proveedor p = mediador().proveedores().buscar(editar);
                req.setAttribute("form", p);
                req.setAttribute("modoEdicion", p != null);
            }
            mostrarListado(req, resp, leerFiltro(req));
        } catch (SQLException e) {
            throw new ServletException("Error al consultar proveedores", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ProveedorServicio proveedores = mediador().proveedores();
        Usuario actor = usuarioSesion(req);
        String accion = accion(req);
        Proveedor p = formulario(req);
        try {
            try {
                switch (accion) {
                    case "registrar" -> {
                        proveedores.registrar(p, actor);
                        flash(req, "ok", "Proveedor '" + p.getRazonSocial() + "' registrado correctamente.");
                    }
                    case "modificar" -> {
                        proveedores.modificar(p, actor);
                        flash(req, "ok", "Proveedor '" + p.getRazonSocial() + "' modificado correctamente.");
                    }
                    case "inactivar" -> {
                        proveedores.inactivar(p.getId(), actor);
                        flash(req, "ok", "El proveedor fue inactivado (baja lógica). Sus facturas y pagos se conservan.");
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
                    Proveedor actual = proveedores.buscar(p.getId());
                    req.setAttribute("modoEdicion", actual != null);
                    p.setRuc(actual == null ? null : actual.getRuc()); // el RUC nunca sale del formulario
                }
                req.setAttribute("form", p);
                mostrarListado(req, resp, new FiltroConsulta());
                return;
            }
            redirigir(req, resp, RUTA);
        } catch (SQLException e) {
            throw new ServletException("Error al guardar el proveedor", e);
        }
    }

    private static Proveedor formulario(HttpServletRequest req) {
        Proveedor p = new Proveedor();
        p.setId(id(req));
        p.setRuc(req.getParameter("ruc"));
        p.setRazonSocial(req.getParameter("razonSocial"));
        p.setDireccion(req.getParameter("direccion"));
        p.setCiudad(req.getParameter("ciudad"));
        p.setTelefono(req.getParameter("telefono"));
        Integer cat = entero(req.getParameter("categoria"));
        p.setIdCategoria(cat == null ? 0 : cat);
        return p;
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp, FiltroConsulta f)
            throws SQLException, ServletException, IOException {
        ColeccionProveedores proveedores = mediador().proveedores().consultar(f);
        req.setAttribute("proveedores", proveedores);
        req.setAttribute("resumen", mediador().proveedores().resumen(proveedores)); // recorrido con Iterator
        req.setAttribute("filtro", f);
        req.setAttribute("categoriasFiltro", mediador().todasLasCategorias());
        if (puedeEditar(req)) {
            req.setAttribute("categorias", mediador().categoriasActivas());
            req.setAttribute("ciudades", ProveedorServicio.CIUDADES);
        }
        mostrar(req, resp, "proveedores");
    }
}
