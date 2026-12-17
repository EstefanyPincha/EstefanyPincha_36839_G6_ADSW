package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Caso de uso "Iniciar Sesión" (RF-SIS-01) con include "Validar Rol" (RF-SIS-06).
 * El resultado del intento lo decide el estado de la cuenta (patrón State,
 * ver {@code ec.trofeossanchez.sgc.estado}).
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends BaseServlet {

    private static final int MINUTOS_INACTIVIDAD = 30; // RF-SIS-02 / RNF-08

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        if (s != null && s.getAttribute(ATTR_USUARIO) != null) {
            Usuario u = (Usuario) s.getAttribute(ATTR_USUARIO);
            redirigir(req, resp, u.getRol().getPaginaInicio());
            return;
        }
        if (req.getParameter("expirada") != null) {
            req.setAttribute("info", "Su sesión se cerró por inactividad (30 minutos). Ingrese nuevamente.");
        } else if (req.getParameter("restablecida") != null) {
            req.setAttribute("info", "Contraseña restablecida. Le enviamos un correo de confirmación; ingrese con la nueva contraseña.");
        } else if (req.getParameter("salida") != null) {
            req.setAttribute("info", "Sesión cerrada correctamente.");
        }
        mostrar(req, resp, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String login = req.getParameter("usuario");
        String clave = req.getParameter("clave");
        try {
            Usuario u = mediador().autenticacion().autenticar(login, clave);
            // Evita fijación de sesión: se descarta la sesión anterior y se crea una nueva
            HttpSession anterior = req.getSession(false);
            if (anterior != null) {
                anterior.invalidate();
            }
            HttpSession s = req.getSession(true);
            s.setMaxInactiveInterval(MINUTOS_INACTIVIDAD * 60);
            s.setAttribute(ATTR_USUARIO, u);
            redirigir(req, resp, u.getRol().getPaginaInicio()); // menú filtrado por rol
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("usuarioIngresado", login);
            mostrar(req, resp, "login");
        } catch (SQLException e) {
            log("Error de base de datos en el inicio de sesión", e);
            req.setAttribute("error", "No fue posible conectar con la base de datos. Intente más tarde.");
            req.setAttribute("usuarioIngresado", login);
            mostrar(req, resp, "login");
        }
    }
}
