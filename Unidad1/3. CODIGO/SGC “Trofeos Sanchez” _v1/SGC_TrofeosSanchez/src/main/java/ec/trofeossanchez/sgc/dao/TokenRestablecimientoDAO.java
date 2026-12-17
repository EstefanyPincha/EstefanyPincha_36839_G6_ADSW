package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.TokenRestablecimiento;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/** Acceso a datos de los enlaces de restablecimiento (RF-SIS-03). */
public class TokenRestablecimientoDAO extends BaseDAO {

    public TokenRestablecimientoDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    public void insertar(Connection c, int idUsuario, String resumen, LocalDateTime creacion, LocalDateTime expiracion)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO TokenRestablecimiento (id_usuario, token, fecha_creacion, fecha_expiracion) VALUES (?,?,?,?)")) {
            ps.setInt(1, idUsuario);
            ps.setString(2, resumen);
            ps.setTimestamp(3, Timestamp.valueOf(creacion));
            ps.setTimestamp(4, Timestamp.valueOf(expiracion));
            ps.executeUpdate();
        }
    }

    /** Busca el enlace y bloquea su fila hasta el fin de la transacción (un enlace, un solo uso). */
    public TokenRestablecimiento buscar(Connection c, String resumen) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id_token, id_usuario, fecha_expiracion, usado "
                + "FROM TokenRestablecimiento WITH (UPDLOCK, ROWLOCK) WHERE token = ?")) {
            ps.setString(1, resumen);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                TokenRestablecimiento t = new TokenRestablecimiento();
                t.setId(rs.getInt("id_token"));
                t.setIdUsuario(rs.getInt("id_usuario"));
                t.setFechaExpiracion(fechaHora(rs, "fecha_expiracion"));
                t.setUsado(rs.getBoolean("usado"));
                return t;
            }
        }
    }

    /** Anula los enlaces sin usar de la cuenta: solo vale el último solicitado. */
    public void anularPendientes(Connection c, int idUsuario) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE TokenRestablecimiento SET usado = 1 WHERE id_usuario = ? AND usado = 0")) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }
}
