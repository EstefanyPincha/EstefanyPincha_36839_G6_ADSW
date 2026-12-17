package ec.trofeossanchez.sgc.controlador;

import ec.trofeossanchez.sgc.config.InicializadorAplicacion;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.util.ArchivoAdjunto;
import ec.trofeossanchez.sgc.util.Formato;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Funcionalidad común de los controladores (capa C del MVC). Los
 * controladores no crean servicios ni DAO: los obtienen del mediador.
 */
public abstract class BaseServlet extends HttpServlet {

    protected MediadorSGC mediador() {
        return (MediadorSGC) getServletContext().getAttribute(InicializadorAplicacion.ATTR_MEDIADOR);
    }

    public static final String ATTR_USUARIO = "usuarioSesion";
    protected static final String VISTAS = "/WEB-INF/vistas/";

    protected Usuario usuarioSesion(HttpServletRequest req) {
        return (Usuario) req.getSession().getAttribute(ATTR_USUARIO);
    }

    protected void mostrar(HttpServletRequest req, HttpServletResponse resp, String vista)
            throws ServletException, IOException {
        req.getRequestDispatcher(VISTAS + vista + ".jsp").forward(req, resp);
    }

    /** Mensaje que sobrevive a un redirect (patrón Post/Redirect/Get). */
    protected void flash(HttpServletRequest req, String tipo, String mensaje) {
        req.getSession().setAttribute("flashTipo", tipo);
        req.getSession().setAttribute("flashMensaje", mensaje);
    }

    protected void redirigir(HttpServletRequest req, HttpServletResponse resp, String ruta) throws IOException {
        resp.sendRedirect(req.getContextPath() + ruta);
    }

    /** Lee los filtros combinados enviados por el formulario de búsqueda. */
    protected FiltroConsulta leerFiltro(HttpServletRequest req) {
        FiltroConsulta f = new FiltroConsulta();
        f.setDesde(Formato.parseIso(req.getParameter("desde")));
        f.setHasta(Formato.parseIso(req.getParameter("hasta")));
        f.setIdProveedor(entero(req.getParameter("proveedor")));
        f.setIdCategoria(entero(req.getParameter("categoria")));
        String estado = req.getParameter("estado");
        f.setEstado(estado == null || estado.isBlank() ? null : estado.trim());
        String texto = req.getParameter("texto");
        f.setTexto(texto == null || texto.isBlank() ? null : texto.trim());
        return f;
    }

    /** Acción del formulario; por defecto "registrar". */
    protected static String accion(HttpServletRequest req) {
        String a = req.getParameter("accion");
        return a == null || a.isBlank() ? "registrar" : a;
    }

    /** Registrar y modificar vuelven a mostrar el formulario si hay un error; las demás acciones redirigen. */
    protected static boolean esFormulario(String accion) {
        return "registrar".equals(accion) || "modificar".equals(accion);
    }

    protected static int id(HttpServletRequest req) {
        Integer id = entero(req.getParameter("id"));
        return id == null ? 0 : id;
    }

    protected static Integer entero(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected static BigDecimal decimal(String s) {
        if (s == null || s.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return BigDecimal.valueOf(-1); // valor inválido: lo rechaza la validación del servicio
        }
    }

    /** Lee un archivo del formulario multipart; null si no se adjuntó. */
    protected static ArchivoAdjunto archivo(HttpServletRequest req, String campo) throws IOException, ServletException {
        Part part = req.getPart(campo);
        if (part == null || part.getSize() == 0) {
            return null;
        }
        try (InputStream in = part.getInputStream()) {
            return new ArchivoAdjunto(part.getSubmittedFileName(), in.readAllBytes());
        }
    }

    /** Envía al navegador un archivo adjunto almacenado (PDF o imagen). */
    protected static void enviarArchivo(HttpServletResponse resp, Path archivo) throws IOException {
        if (archivo == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String nombre = archivo.getFileName().toString().toLowerCase();
        resp.setContentType(nombre.endsWith(".pdf") ? "application/pdf" : nombre.endsWith(".png") ? "image/png" : "image/jpeg");
        resp.setHeader("Content-Disposition", "inline; filename=\"" + archivo.getFileName() + "\"");
        resp.setContentLengthLong(Files.size(archivo));
        Files.copy(archivo, resp.getOutputStream());
    }

    /** Solo los roles con edición (Analista) pueden registrar o modificar en Gestionar Compras. */
    protected boolean puedeEditar(HttpServletRequest req) {
        Usuario u = usuarioSesion(req);
        return u != null && u.getRol().isPuedeEditar();
    }
}
