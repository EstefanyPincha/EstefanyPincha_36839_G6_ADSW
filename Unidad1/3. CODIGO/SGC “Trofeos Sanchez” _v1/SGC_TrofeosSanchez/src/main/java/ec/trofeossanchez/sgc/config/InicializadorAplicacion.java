package ec.trofeossanchez.sgc.config;

import ec.trofeossanchez.sgc.dao.BitacoraDAO;
import ec.trofeossanchez.sgc.dao.CategoriaDAO;
import ec.trofeossanchez.sgc.dao.FacturaDAO;
import ec.trofeossanchez.sgc.dao.PagoDAO;
import ec.trofeossanchez.sgc.dao.ProductoDAO;
import ec.trofeossanchez.sgc.dao.ProveedorDAO;
import ec.trofeossanchez.sgc.dao.TokenRestablecimientoDAO;
import ec.trofeossanchez.sgc.dao.UsuarioDAO;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.mediador.MediadorSGCConcreto;
import ec.trofeossanchez.sgc.modelo.Rol;
import ec.trofeossanchez.sgc.modelo.Usuario;
import ec.trofeossanchez.sgc.servicio.AutenticacionServicio;
import ec.trofeossanchez.sgc.servicio.BitacoraServicio;
import ec.trofeossanchez.sgc.servicio.CategoriaServicio;
import ec.trofeossanchez.sgc.servicio.CorreoServicio;
import ec.trofeossanchez.sgc.servicio.FacturaServicio;
import ec.trofeossanchez.sgc.servicio.PagoServicio;
import ec.trofeossanchez.sgc.servicio.ProductoServicio;
import ec.trofeossanchez.sgc.servicio.ProveedorServicio;
import ec.trofeossanchez.sgc.servicio.RestablecimientoServicio;
import ec.trofeossanchez.sgc.servicio.UsuarioServicio;
import ec.trofeossanchez.sgc.util.AlmacenArchivos;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Arranque de la aplicación.
 * <ol>
 *   <li>Crea el proveedor de conexiones, los DAO y el almacén de archivos.</li>
 *   <li>Crea el <b>mediador</b> y registra en él a cada colega (servicio). Cada
 *       colega recibe el mediador por constructor y no conoce a los demás.</li>
 *   <li>Deja el mediador en el contexto de la aplicación para los controladores.</li>
 *   <li>Si la tabla Usuario está vacía, crea las tres cuentas iniciales con
 *       contraseña bcrypt (el script SQL nunca contiene contraseñas, RNF-02).</li>
 * </ol>
 */
@WebListener
public class InicializadorAplicacion implements ServletContextListener {

    public static final String ATTR_MEDIADOR = "mediadorSGC";

    private static final Logger LOG = Logger.getLogger(InicializadorAplicacion.class.getName());

    private ConexionBD conexion;
    private CorreoServicio correo;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ConexionBD conexion = new ConexionBD();
        this.conexion = conexion;
        String carpeta = conexion.getPropiedad("archivos.carpeta",
                Paths.get(System.getProperty("user.home"), "SGC_TrofeosSanchez", "archivos").toString());
        AlmacenArchivos almacen = new AlmacenArchivos(carpeta);
        UsuarioDAO usuarioDAO = new UsuarioDAO(conexion);

        MediadorSGCConcreto mediador = new MediadorSGCConcreto();
        mediador.registrar(new BitacoraServicio(mediador, conexion, new BitacoraDAO(conexion)));
        mediador.registrar(new AutenticacionServicio(mediador, conexion, usuarioDAO));
        this.correo = new CorreoServicio(mediador, conexion, Paths.get(carpeta, "correos-prueba"));
        mediador.registrar(correo);
        mediador.registrar(new RestablecimientoServicio(mediador, conexion, usuarioDAO,
                new TokenRestablecimientoDAO(conexion)));
        mediador.registrar(new UsuarioServicio(mediador, conexion, usuarioDAO));
        mediador.registrar(new CategoriaServicio(mediador, conexion, new CategoriaDAO(conexion)));
        mediador.registrar(new ProveedorServicio(mediador, conexion, new ProveedorDAO(conexion)));
        mediador.registrar(new ProductoServicio(mediador, conexion, new ProductoDAO(conexion)));
        mediador.registrar(new FacturaServicio(mediador, conexion, new FacturaDAO(conexion), almacen));
        mediador.registrar(new PagoServicio(mediador, conexion, new PagoDAO(conexion), almacen));
        sce.getServletContext().setAttribute(ATTR_MEDIADOR, (MediadorSGC) mediador);
        LOG.info("SGC: mediador inicializado. Archivos adjuntos en " + carpeta);

        crearCuentasIniciales(conexion, usuarioDAO);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (correo != null) {
            correo.close();
        }
        if (conexion != null) {
            conexion.close(); // libera las conexiones del pool al detener o redesplegar
            LOG.info("SGC: pool de conexiones cerrado.");
        }
    }

    private static void crearCuentasIniciales(ConexionBD conexion, UsuarioDAO dao) {
        try {
            if (dao.contar() > 0) {
                return;
            }
            try (Connection c = conexion.getConexion()) {
                c.setAutoCommit(false);
                try {
                    dao.insertar(c, cuenta("Brayan Criollo", "bcriollo", "bcriollo@trofeossanchez.com", Rol.ADMINISTRADOR, "Admin2026"));
                    dao.insertar(c, cuenta("Daysi Gualán", "dgualan", "dgualan@trofeossanchez.com", Rol.ANALISTA, "Analista2026"));
                    dao.insertar(c, cuenta("Javier Sánchez", "jsanchez", "jsanchez@trofeossanchez.com", Rol.GERENTE, "Gerente2026"));
                    c.commit();
                    LOG.info("SGC: cuentas iniciales creadas (ver README).");
                } catch (SQLException e) {
                    c.rollback();
                    throw e;
                }
            }
        } catch (SQLException | RuntimeException e) {
            LOG.log(Level.SEVERE, "SGC: no se pudo verificar/crear las cuentas iniciales. "
                    + "Revise db.properties y que el script SGC_Nivel0.sql se haya ejecutado.", e);
        }
    }

    private static Usuario cuenta(String nombre, String login, String correo, Rol rol, String clave) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setUsuario(login);
        u.setCorreo(correo);
        u.setRol(rol);
        u.setPasswordHash(UsuarioServicio.hash(clave));
        return u;
    }
}
