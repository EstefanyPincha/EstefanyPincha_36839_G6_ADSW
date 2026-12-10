package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.modelo.Rol;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.ValidacionException;
import ec.trofeossanchez.sgc.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Caso de uso "Gestionar Usuarios" (RF-SIS-05): registrar, modificar e inactivar cuentas. */
@WebServlet(name = "UsuarioServlet", urlPatterns = {"/app/usuarios"})
public class UsuarioServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Integer editar = entero(req.getParameter("editar"));
            if (editar != null) {
                Usuario u = mediador().usuarios().buscar(editar);
                if (u != null) {
                    req.setAttribute("form", u);
                    req.setAttribute("modoEdicion", true);
                }
            }
            cargarYMostrar(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Error al consultar usuarios", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Usuario actor = usuarioSesion(req);
        String accion = req.getParameter("accion");
        Usuario form = formulario(req);
        try {
            switch (accion == null ? "" : accion) {
                case "crear" -> {
                    mediador().usuarios().crear(form, req.getParameter("clave"), actor);
                    flash(req, "ok", "Usuario '" + form.getUsuario() + "' creado correctamente.");
                }
                case "actualizar" -> {
                    mediador().usuarios().actualizar(form, actor);
                    flash(req, "ok", "Usuario actualizado correctamente.");
                }
                case "inactivar" -> {
                    mediador().usuarios().inactivar(form.getId(), actor);
                    flash(req, "ok", "La cuenta fue inactivada (baja lógica). Su historial se conserva.");
                }
                default -> flash(req, "error", "Acción no válida.");
            }
            redirigir(req, resp, "/app/usuarios");
        } catch (ValidacionException e) {
            if ("inactivar".equals(accion)) {
                flash(req, "error", e.getMessage());
                redirigir(req, resp, "/app/usuarios");
                return;
            }
            req.setAttribute("error", e.getMessage());
            req.setAttribute("form", form);
            req.setAttribute("modoEdicion", "actualizar".equals(accion));
            try {
                cargarYMostrar(req, resp);
            } catch (SQLException ex) {
                throw new ServletException(ex);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al guardar el usuario", e);
        }
    }

    private void cargarYMostrar(HttpServletRequest req, HttpServletResponse resp)
            throws SQLException, ServletException, IOException {
        req.setAttribute("usuarios", mediador().usuarios().listar());
        req.setAttribute("roles", Rol.values());
        req.setAttribute("hoy", Formato.fecha(java.time.LocalDate.now()));
        req.setAttribute("minFin", Formato.iso(java.time.LocalDate.now().plusDays(1)));
        mostrar(req, resp, "usuarios");
    }

    private static Usuario formulario(HttpServletRequest req) {
        Usuario u = new Usuario();
        Integer id = entero(req.getParameter("id"));
        u.setId(id == null ? 0 : id);
        u.setNombre(req.getParameter("nombre"));
        u.setUsuario(req.getParameter("usuario"));
        u.setCorreo(req.getParameter("correo"));
        u.setTelefono(req.getParameter("telefono"));
        String rol = req.getParameter("rol");
        if (rol != null && !rol.isBlank()) {
            try {
                u.setRol(Rol.valueOf(rol));
            } catch (IllegalArgumentException e) {
                u.setRol(null);
            }
        }
        u.setFechaFinalizacion(Formato.parseIso(req.getParameter("fechaFin")));
        return u;
    }
}
