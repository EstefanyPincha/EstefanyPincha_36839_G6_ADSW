package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.iterador.ColeccionFacturas;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Panel principal del bloque Gestionar Compras (Analista y Gerente). */
@WebServlet(name = "InicioServlet", urlPatterns = {"/app/inicio"})
public class InicioServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        MediadorSGC m = mediador();
        try {
            ColeccionFacturas facturas = m.facturas().consultar(new FiltroConsulta());
            req.setAttribute("resumen", m.facturas().resumen(facturas)); // recorrido con Iterator
            req.setAttribute("ultimas", facturas.primeras(5));
            req.setAttribute("proveedoresActivos", m.proveedoresActivos().size());
            req.setAttribute("productosActivos", m.productosActivos().size());
        } catch (SQLException e) {
            throw new ServletException("Error al cargar el panel principal", e);
        }
        mostrar(req, resp, "inicio");
    }
}
