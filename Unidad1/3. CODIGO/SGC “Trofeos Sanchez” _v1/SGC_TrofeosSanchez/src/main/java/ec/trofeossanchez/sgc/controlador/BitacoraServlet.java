package ec.trofeossanchez.sgc.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Consulta de la bitácora de auditoría por el Administrador (RNF-07 CA-03). */
@WebServlet(name = "BitacoraServlet", urlPatterns = {"/app/bitacora"})
public class BitacoraServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("registros", mediador().bitacora().listarRecientes(300));
        } catch (SQLException e) {
            throw new ServletException("Error al consultar la bitácora", e);
        }
        mostrar(req, resp, "bitacora");
    }
}
