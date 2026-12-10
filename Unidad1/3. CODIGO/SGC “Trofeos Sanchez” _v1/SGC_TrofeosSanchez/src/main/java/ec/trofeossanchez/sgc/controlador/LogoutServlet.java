package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.Usuario;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Caso de uso "Cerrar Sesión" (RF-SIS-02): invalida la sesión y vuelve al login. */
@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession s = req.getSession(false);
        if (s != null) {
            Object u = s.getAttribute(ATTR_USUARIO);
            if (u instanceof Usuario usuario) {
                mediador().autenticacion().registrarCierre(usuario, "Cierre de sesión explícito");
            }
            s.removeAttribute(ATTR_USUARIO); // evita que OyenteSesion lo registre como cierre por inactividad
            s.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login?salida=1");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        doPost(req, resp);
    }
}
