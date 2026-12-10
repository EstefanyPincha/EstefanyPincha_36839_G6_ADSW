package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.RegistroBitacora;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Bitácora de auditoría: usuario, fecha/hora (segundos) y tipo de acción (RNF-07). */
public class BitacoraDAO extends BaseDAO {

    public BitacoraDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    /** Registra dentro de una transacción existente. */
    public void registrar(Connection c, Integer idUsuario, String login, String accion, String detalle) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Bitacora (id_usuario, usuario_login, accion, detalle) VALUES (?,?,?,?)")) {
            if (idUsuario == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, idUsuario);
            }
            ps.setString(2, login == null ? null : truncar(login, 30));
            ps.setString(3, accion);
            ps.setString(4, detalle == null ? null : truncar(detalle, 400));
            ps.executeUpdate();
        }
    }

    /** Registra en una conexión propia (acciones que no modifican otros datos). */
    public void registrar(Integer idUsuario, String login, String accion, String detalle) throws SQLException {
        try (Connection c = abrir()) {
            registrar(c, idUsuario, login, accion, detalle);
        }
    }

    /** Lista los registros más recientes, depurando antes los de más de 1 año (RNF-07 CA-02). */
    public List<RegistroBitacora> listarRecientes(int limite) throws SQLException {
        List<RegistroBitacora> lista = new ArrayList<>();
        try (Connection c = abrir()) {
            try (PreparedStatement del = c.prepareStatement(
                    "DELETE FROM Bitacora WHERE fecha < DATEADD(YEAR, -1, SYSDATETIME())")) {
                del.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT TOP (?) id_bitacora, usuario_login, fecha, accion, detalle FROM Bitacora ORDER BY fecha DESC, id_bitacora DESC")) {
                ps.setInt(1, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        RegistroBitacora r = new RegistroBitacora();
                        r.setId(rs.getLong("id_bitacora"));
                        r.setUsuario(rs.getString("usuario_login"));
                        r.setFecha(fechaHora(rs, "fecha"));
                        r.setAccion(rs.getString("accion"));
                        r.setDetalle(rs.getString("detalle"));
                        lista.add(r);
                    }
                }
            }
        }
        return lista;
    }

    private static String truncar(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
