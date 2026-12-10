package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.config.InicializadorAplicacion;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Modulo;
import ec.trofeossanchez.sgc.modelo.Usuario;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Caso de uso "Validar Rol" (RF-SIS-06 / RNF-01).
 * <p>
 * Intercepta todas las rutas {@code /app/*}: exige una sesión activa y
 * comprueba que el rol del usuario tenga permiso sobre el módulo solicitado.
 * Cualquier acceso fuera del rol se rechaza con el mensaje
 * 'No tiene permisos para acceder a este módulo' y se audita (a través
 * del mediador). En Gestionar Compras solo el Analista puede enviar
 * formularios (registrar o modificar); el Gerente General solo consulta.
 */
@WebFilter(filterName = "FiltroSeguridad", urlPatterns = {"/app/*"})
public class FiltroSeguridad extends HttpFilter {

    public static final String MSG_SIN_PERMISO = "No tiene permisos para acceder a este módulo";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpSession s = req.getSession(false);
        Usuario u = s == null ? null : (Usuario) s.getAttribute(BaseServlet.ATTR_USUARIO);
        if (u == null) {
            boolean expirada = req.getRequestedSessionId() != null && !req.isRequestedSessionIdValid();
            resp.sendRedirect(req.getContextPath() + "/login" + (expirada ? "?expirada=1" : ""));
            return;
        }

        // Evita que el navegador muestre páginas protegidas desde caché tras cerrar sesión
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        Modulo modulo = Modulo.desdeRuta(req.getServletPath());
        if (modulo == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        boolean escritura = "POST".equalsIgnoreCase(req.getMethod()) && modulo.isCompras() && !u.getRol().isPuedeEditar();
        if (!u.getRol().puedeAcceder(modulo) || escritura) {
            MediadorSGC mediador = (MediadorSGC) getServletContext().getAttribute(InicializadorAplicacion.ATTR_MEDIADOR);
            mediador.notificar(null, Evento.ACCESO_DENEGADO, u,
                    "Módulo " + modulo.getEtiqueta() + (escritura ? " (registro no permitido)" : ""));
            req.setAttribute("mensaje", MSG_SIN_PERMISO);
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/WEB-INF/vistas/sin-permiso.jsp").forward(req, resp);
            return;
        }
        req.setAttribute("moduloActual", modulo);
        chain.doFilter(req, resp);
    }
}
