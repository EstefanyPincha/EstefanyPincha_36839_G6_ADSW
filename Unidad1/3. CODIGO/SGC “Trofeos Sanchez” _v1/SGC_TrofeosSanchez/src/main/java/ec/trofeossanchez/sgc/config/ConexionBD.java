package ec.trofeossanchez.sgc.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Proveedor de conexiones a SQL Server.
 * <p>
 * Es una clase normal (no Singleton): el {@code MediadorSGC} crea una
 * instancia al arrancar la aplicación y la entrega por constructor a cada
 * servicio y DAO (inyección de dependencias). Cada operación pide su propia
 * conexión porque {@link Connection} no es seguro entre hilos; las conexiones
 * salen de un pool (HikariCP), así no se repite el saludo cifrado con
 * SQL Server en cada consulta. Al cerrar la conexión vuelve al pool.
 */
public class ConexionBD implements AutoCloseable {

    private final Properties config = new Properties();
    private final HikariDataSource pool;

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
        String usuario = valorConEntorno("db.usuario", "SGC_DB_USUARIO");
        String clave = valorConEntorno("db.clave", "SGC_DB_CLAVE");

        HikariConfig hc = new HikariConfig();
        hc.setPoolName("SGC-Pool");
        hc.setDriverClassName(config.getProperty("db.driver", "com.microsoft.sqlserver.jdbc.SQLServerDriver"));
        hc.setJdbcUrl(config.getProperty("db.url"));
        if (usuario != null && !usuario.isBlank()) { // sin usuario: autenticación integrada de Windows
            hc.setUsername(usuario);
            hc.setPassword(clave);
        }
        hc.setMaximumPoolSize(Integer.parseInt(config.getProperty("db.pool.maximo", "10")));
        hc.setMinimumIdle(Integer.parseInt(config.getProperty("db.pool.minimo", "2")));
        hc.setConnectionTimeout(15_000);
        // No falla el despliegue si SQL Server aún no está listo; el error aparece al primer uso
        hc.setInitializationFailTimeout(-1);
        this.pool = new HikariDataSource(hc);
    }

    public Connection getConexion() throws SQLException {
        return pool.getConnection();
    }

    /** Cierra el pool al detener o redesplegar la aplicación. */
    @Override
    public void close() {
        pool.close();
    }

    /** Lee otras propiedades de configuración (p. ej. la carpeta de archivos adjuntos). */
    public String getPropiedad(String nombre, String porDefecto) {
        return config.getProperty(nombre, porDefecto);
    }

    /** Propiedad de configuración; si existe la variable de entorno, tiene prioridad. */
    public String getConfiguracion(String propiedad, String variable, String porDefecto) {
        String valor = valorConEntorno(propiedad, variable);
        return valor == null || valor.isBlank() ? porDefecto : valor.trim();
    }

    private String valorConEntorno(String propiedad, String variable) {
        String env = System.getenv(variable);
        return (env != null && !env.isBlank()) ? env : config.getProperty(propiedad);
    }
}
