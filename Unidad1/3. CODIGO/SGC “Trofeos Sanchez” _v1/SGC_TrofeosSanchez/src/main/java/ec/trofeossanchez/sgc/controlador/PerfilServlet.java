package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Caso de uso "Gestionar Perfil" (RF-SIS-04): cada usuario edita solo su propia cuenta. */
@WebServlet(name = "PerfilServlet", urlPatterns = {"/app/perfil"})
public class PerfilServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("form", mediador().usuarios().buscar(usuarioSesion(req).getId()));
        } catch (SQLException e) {
            throw new ServletException("Error al consultar el perfil", e);
        }
        mostrar(req, resp, "perfil");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario datos = new Usuario(); // la cuenta que se modifica es siempre la de la sesión
        datos.setNombre(req.getParameter("nombre"));
        datos.setCorreo(req.getParameter("correo"));
        datos.setTelefono(req.getParameter("telefono"));
        try {
            Usuario guardado = mediador().usuarios().actualizarPerfil(datos, usuarioSesion(req));
            req.getSession().setAttribute(ATTR_USUARIO, guardado);
            flash(req, "ok", "Perfil actualizado correctamente.");
            redirigir(req, resp, "/app/perfil");
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", datos);
            mostrar(req, resp, "perfil");
        } catch (SQLException e) {
            throw new ServletException("Error al guardar el perfil", e);
        }
    }
}
