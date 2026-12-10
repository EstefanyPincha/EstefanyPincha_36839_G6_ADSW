package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.mediador.Colega;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Base de los servicios: cada servicio es un colega del mediador y ejecuta
 * sus operaciones de registro dentro de una transacción (RNF-05).
 */
public abstract class ServicioBase extends Colega {

    /** Trabajo que se ejecuta dentro de una transacción. */
    @FunctionalInterface
    protected interface Trabajo<T> {
        T ejecutar(Connection c) throws SQLException, ValidacionException;
    }

    protected final ConexionBD conexionBD;

    protected ServicioBase(MediadorSGC mediador, ConexionBD conexionBD) {
        super(mediador);
        this.conexionBD = conexionBD;
    }

    /** Ejecuta el trabajo de forma atómica: confirma todo o revierte todo. */
    protected <T> T enTransaccion(Trabajo<T> trabajo) throws SQLException, ValidacionException {
        try (Connection c = conexionBD.getConexion()) {
            c.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(c);
                c.commit();
                return resultado;
            } catch (SQLException | ValidacionException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
