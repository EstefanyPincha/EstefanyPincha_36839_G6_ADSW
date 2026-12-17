package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.iterador.ColeccionCategorias;
import ec.trofeossanchez.sgc.modelo.Categoria;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.CategoriaServicio;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Módulo Categorías (solo Analista): registrar, modificar, filtrar, panel de
 * control, inactivar y eliminar (RF-CAT-01 a RF-CAT-06).
 */
@WebServlet(name = "CategoriaServlet", urlPatterns = {"/app/categorias"})
public class CategoriaServlet extends BaseServlet {

    private static final String RUTA = "/app/categorias";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer editar = entero(req.getParameter("editar"));
            if (editar != null) {
                prepararEdicion(req, mediador().categorias().buscar(editar));
            }
            mostrarListado(req, resp, leerFiltro(req));
        } catch (SQLException e) {
            throw new ServletException("Error al consultar categorías", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        CategoriaServicio categorias = mediador().categorias();
        Usuario actor = usuarioSesion(req);
        String accion = accion(req);
        String nombre = req.getParameter("nombre");
        int id = id(req);
        try {
            try {
                switch (accion) {
                    case "registrar" -> flash(req, "ok",
                            "Categoría registrada con el código " + categorias.registrar(nombre, actor) + ".");
                    case "modificar" -> {
                        categorias.modificar(id, nombre, actor);
                        flash(req, "ok", "Categoría modificada correctamente.");
                    }
                    case "inactivar" -> {
                        categorias.inactivar(id, actor);
                        flash(req, "ok", "La categoría fue inactivada (baja lógica).");
                    }
                    case "eliminar" -> {
                        categorias.eliminar(id, "1".equals(req.getParameter("confirmado")), actor);
                        flash(req, "ok", "La categoría fue eliminada definitivamente.");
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
                    prepararEdicion(req, categorias.buscar(id));
                }
                req.setAttribute("nombreIngresado", nombre);
                mostrarListado(req, resp, new FiltroConsulta());
                return;
            }
            redirigir(req, resp, RUTA);
        } catch (SQLException e) {
            throw new ServletException("Error al guardar la categoría", e);
        }
    }

    private static void prepararEdicion(HttpServletRequest req, Categoria cat) {
        if (cat != null) {
            req.setAttribute("modoEdicion", true);
            req.setAttribute("form", cat);
            req.setAttribute("nombreIngresado", cat.getNombre());
        }
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp, FiltroConsulta f)
            throws SQLException, ServletException, IOException {
        ColeccionCategorias categorias = mediador().categorias().consultar(f);
        req.setAttribute("categorias", categorias);
        req.setAttribute("resumen", mediador().categorias().resumen(categorias)); // recorrido con Iterator
        req.setAttribute("filtro", f);
        mostrar(req, resp, "categorias");
    }
}
