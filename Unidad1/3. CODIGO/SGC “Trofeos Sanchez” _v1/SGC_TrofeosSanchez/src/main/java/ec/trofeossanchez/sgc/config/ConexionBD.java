package ec.trofeossanchez.sgc.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Proveedor de conexiones a SQL Server.
 * <p>
 * Es una clase normal (no Singleton): el {@code MediadorSGC} crea una
 * instancia al arrancar la aplicación y la entrega por constructor a cada
 * servicio y DAO (inyección de dependencias). Cada operación abre su propia
 * conexión porque {@link Connection} no es seguro entre hilos.
 */
public class ConexionBD {

    private final Properties config = new Properties();
    private final String url;
    private final String usuario;
    private final String clave;

    public ConexionBD() {
        this("db.properties");
    }

    public ConexionBD(String recurso) {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream(recurso)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró el archivo " + recurso + " en el classpath");
            }
            config.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + recurso, e);
        }
        this.url = config.getProperty("db.url");
        this.usuario = valorConEntorno("db.usuario", "SGC_DB_USUARIO");
        this.clave = valorConEntorno("db.clave", "SGC_DB_CLAVE");
        try {
            Class.forName(config.getProperty("db.driver", "com.microsoft.sqlserver.jdbc.SQLServerDriver"));
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver JDBC de SQL Server no disponible", e);
        }
    }

    public Connection getConexion() throws SQLException {
        if (usuario == null || usuario.isBlank()) {
            return DriverManager.getConnection(url);
        }
        return DriverManager.getConnection(url, usuario, clave);
    }

    /** Lee otras propiedades de configuración (p. ej. la carpeta de archivos adjuntos). */
    public String getPropiedad(String nombre, String porDefecto) {
        return config.getProperty(nombre, porDefecto);
    }

    private String valorConEntorno(String propiedad, String variable) {
        String env = System.getenv(variable);
        return (env != null && !env.isBlank()) ? env : config.getProperty(propiedad);
    }
}
