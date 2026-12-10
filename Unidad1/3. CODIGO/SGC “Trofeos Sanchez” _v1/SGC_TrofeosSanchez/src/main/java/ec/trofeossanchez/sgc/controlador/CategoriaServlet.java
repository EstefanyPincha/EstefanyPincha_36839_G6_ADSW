package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Módulo Categorías (solo Analista): registrar (RF-CAT-01) y filtrar (RF-CAT-03). */
@WebServlet(name = "CategoriaServlet", urlPatterns = {"/app/categorias"})
public class CategoriaServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        mostrarListado(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nombre = req.getParameter("nombre");
        try {
            String codigo = mediador().categorias().registrar(nombre, usuarioSesion(req));
            flash(req, "ok", "Categoría registrada con el código " + codigo + ".");
            redirigir(req, resp, "/app/categorias");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("nombreIngresado", nombre);
            mostrarListado(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al registrar la categoría", e);
        }
    }

    private void mostrarListado(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        FiltroConsulta f = leerFiltro(req);
        try {
            req.setAttribute("categorias", mediador().categorias().listar(f));
        } catch (SQLException e) {
            throw new ServletException("Error al consultar categorías", e);
        }
        req.setAttribute("filtro", f);
        mostrar(req, resp, "categorias");
    }
}
