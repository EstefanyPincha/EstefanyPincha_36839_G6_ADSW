package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Utilidades comunes de los DAO. El proveedor de conexiones {@link ConexionBD}
 * se recibe por constructor (inyección de dependencias), ya no es un Singleton.
 */
public abstract class BaseDAO {

    private final ConexionBD conexionBD;

    protected BaseDAO(ConexionBD conexionBD) {
        this.conexionBD = conexionBD;
    }

    protected Connection abrir() throws SQLException {
        return conexionBD.getConexion();
    }

    /** Asigna los parámetros de una consulta dinámica (filtros combinados). */
    protected static void asignar(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object o = params.get(i);
            if (o instanceof LocalDate d) {
                ps.setDate(i + 1, Date.valueOf(d));
            } else if (o instanceof LocalDateTime t) {
                ps.setTimestamp(i + 1, Timestamp.valueOf(t));
            } else {
                ps.setObject(i + 1, o);
            }
        }
    }

    protected static LocalDate fecha(ResultSet rs, String columna) throws SQLException {
        Date d = rs.getDate(columna);
        return d == null ? null : d.toLocalDate();
    }

    protected static LocalDateTime fechaHora(ResultSet rs, String columna) throws SQLException {
        Timestamp t = rs.getTimestamp(columna);
        return t == null ? null : t.toLocalDateTime();
    }

    /** Escapa comodines de LIKE para búsquedas por coincidencia parcial. */
    protected static String like(String texto) {
        return "%" + texto.trim().replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
    }
}
