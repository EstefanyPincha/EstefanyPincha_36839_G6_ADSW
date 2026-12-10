package ec.trofeossanchez.sgc.config;

import ec.trofeossanchez.sgc.controlador.BaseServlet;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Usuario;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/**
 * RF-SIS-02: cuando el servidor destruye una sesión por 30 minutos de
 * inactividad, se audita el cierre automático. (El cierre explícito retira
 * el usuario de la sesión antes de invalidarla, por eso no se registra dos veces.)
 */
@WebListener
public class OyenteSesion implements HttpSessionListener {

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        Object u = se.getSession().getAttribute(BaseServlet.ATTR_USUARIO);
        Object m = se.getSession().getServletContext().getAttribute(InicializadorAplicacion.ATTR_MEDIADOR);
        if (u instanceof Usuario usuario && m instanceof MediadorSGC mediador) {
            mediador.autenticacion().registrarCierre(usuario, "Cierre automático por 30 minutos de inactividad");
        }
    }
}
