package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Caso de uso "Restablecer Contraseña" (RF-SIS-03). Es público: no exige sesión.
 * <ul>
 *   <li>{@code /recuperar}: solicitar el enlace con el correo registrado.</li>
 *   <li>{@code /restablecer?token=...}: abrir el enlace y definir la nueva contraseña.</li>
 * </ul>
 * Lo que se permite con cada enlace lo decide su estado (patrón State).
 */
@WebServlet(name = "RestablecerServlet", urlPatterns = {"/recuperar", "/restablecer"})
public class RestablecerServlet extends BaseServlet {

    private static final String MSG_SOLICITUD = "Si el correo pertenece a una cuenta activa, recibirá en máximo 1 minuto "
            + "un enlace válido por 30 minutos.";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        proteger(resp);
        if (esSolicitud(req)) {
            mostrar(req, resp, "recuperar");
            return;
        }
        String token = req.getParameter("token");
        try {
            mediador().restablecimiento().comprobar(token);
            req.setAttribute("token", token);
            mostrar(req, resp, "restablecer");
        } catch (ValidacionException e) {
            enlaceRechazado(req, resp, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("Error al comprobar el enlace", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        proteger(resp);
        try {
            if (esSolicitud(req)) {
                solicitar(req, resp);
            } else {
                restablecer(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al restablecer la contraseña", e);
        }
    }

    private void solicitar(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String correo = req.getParameter("correo");
        try {
            mediador().restablecimiento().solicitar(correo);
            req.setAttribute("info", MSG_SOLICITUD);
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("correoIngresado", correo);
        }
        mostrar(req, resp, "recuperar");
    }

    private void restablecer(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        String token = req.getParameter("token");
        try {
            mediador().restablecimiento().comprobar(token);
        } catch (ValidacionException e) {
            enlaceRechazado(req, resp, e.getMessage());
            return;
        }
        try {
            mediador().restablecimiento().restablecer(token, req.getParameter("clave"), req.getParameter("clave2"));
            redirigir(req, resp, "/login?restablecida=1");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("token", token);
            mostrar(req, resp, "restablecer");
        }
    }

    /** Enlace expirado, usado o inexistente: muestra el motivo y permite solicitar otro. */
    private void enlaceRechazado(HttpServletRequest req, HttpServletResponse resp, String mensaje)
            throws ServletException, IOException {
        req.setAttribute("error", mensaje);
        mostrar(req, resp, "recuperar");
    }

    /** El token va en la URL: no debe quedar en caché ni enviarse a otros sitios como referencia. */
    private static void proteger(HttpServletResponse resp) {
        resp.setHeader("Cache-Control", "no-store");
        resp.setHeader("Referrer-Policy", "no-referrer");
    }

    private static boolean esSolicitud(HttpServletRequest req) {
        return "/recuperar".equals(req.getServletPath());
    }
}
