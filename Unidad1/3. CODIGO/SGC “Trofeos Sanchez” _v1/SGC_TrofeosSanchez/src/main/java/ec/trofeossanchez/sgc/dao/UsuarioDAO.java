package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.Rol;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de cuentas de usuario. Los métodos que reciben una
 * {@link Connection} participan en la transacción del servicio que los llama
 * (RNF-05: operaciones atómicas).
 */
public class UsuarioDAO extends BaseDAO {

    public UsuarioDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    private static final String COLUMNAS =
            "id_usuario, nombre, usuario, correo, telefono, password_hash, id_rol, activo, "
            + "fecha_creacion, fecha_finalizacion, intentos_fallidos, bloqueado_hasta";

    public Usuario buscarPorUsuario(Connection c, String login) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNAS + " FROM Usuario WHERE usuario = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorCorreo(Connection c, String correo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNAS + " FROM Usuario WHERE correo = ?")) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        try (Connection c = abrir()) {
            return buscarPorId(c, id);
        }
    }

    public Usuario buscarPorId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNAS + " FROM Usuario WHERE id_usuario = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Connection c = abrir();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNAS + " FROM Usuario ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public int contar() throws SQLException {
        try (Connection c = abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Usuario")) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public boolean existeUsuario(Connection c, String login) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Usuario WHERE usuario = ?")) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existeCorreo(Connection c, String correo, int excluirId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Usuario WHERE correo = ? AND id_usuario <> ?")) {
            ps.setString(1, correo);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Inserta la cuenta; la fecha de creación la asigna la BD (RF-SIS-05 CA-07). */
    public int insertar(Connection c, Usuario u) throws SQLException {
        String sql = "INSERT INTO Usuario (nombre, usuario, correo, telefono, password_hash, id_rol, fecha_finalizacion) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getUsuario());
            ps.setString(3, u.getCorreo());
            setTelefono(ps, 4, u.getTelefono());
            ps.setString(5, u.getPasswordHash());
            ps.setInt(6, u.getRol().getId());
            setFecha(ps, 7, u);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Modifica la cuenta. El campo 'usuario' y la fecha de creación no son editables. */
    public void actualizar(Connection c, Usuario u) throws SQLException {
        String sql = "UPDATE Usuario SET nombre=?, correo=?, telefono=?, id_rol=?, fecha_finalizacion=? WHERE id_usuario=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getCorreo());
            setTelefono(ps, 3, u.getTelefono());
            ps.setInt(4, u.getRol().getId());
            setFecha(ps, 5, u);
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    public void actualizarPerfil(Connection c, int id, String nombre, String correo, String telefono) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Usuario SET nombre=?, correo=?, telefono=? WHERE id_usuario=?")) {
            ps.setString(1, nombre);
            ps.setString(2, correo);
            setTelefono(ps, 3, telefono);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    /** Guarda el hash bcrypt de la nueva contraseña (RF-SIS-03). */
    public void cambiarClave(Connection c, int id, String passwordHash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Usuario SET password_hash=? WHERE id_usuario=?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(Connection c, int id, boolean activo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Usuario SET activo=? WHERE id_usuario=?")) {
            ps.setBoolean(1, activo);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void registrarIntentoFallido(Connection c, int id, int intentos, LocalDateTime bloqueadoHasta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Usuario SET intentos_fallidos=?, bloqueado_hasta=? WHERE id_usuario=?")) {
            ps.setInt(1, intentos);
            if (bloqueadoHasta == null) {
                ps.setNull(2, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(2, Timestamp.valueOf(bloqueadoHasta));
            }
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    public void reiniciarIntentos(Connection c, int id) throws SQLException {
        registrarIntentoFallido(c, id, 0, null);
    }

    /** Inactiva automáticamente las cuentas cuya fecha de finalización ya llegó (RF-SIS-05 CA-06). */
    public int inactivarVencidas(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Usuario SET activo = 0 WHERE activo = 1 AND fecha_finalizacion IS NOT NULL "
                + "AND fecha_finalizacion <= CAST(GETDATE() AS DATE)")) {
            return ps.executeUpdate();
        }
    }

    private static void setTelefono(PreparedStatement ps, int i, String telefono) throws SQLException {
        if (telefono == null || telefono.isBlank()) {
            ps.setNull(i, Types.CHAR);
        } else {
            ps.setString(i, telefono);
        }
    }

    private static void setFecha(PreparedStatement ps, int i, Usuario u) throws SQLException {
        if (u.getFechaFinalizacion() == null) {
            ps.setNull(i, Types.DATE);
        } else {
            ps.setDate(i, Date.valueOf(u.getFechaFinalizacion()));
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id_usuario"));
        u.setNombre(rs.getString("nombre"));
        u.setUsuario(rs.getString("usuario"));
        u.setCorreo(rs.getString("correo"));
        u.setTelefono(rs.getString("telefono"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRol(Rol.desdeId(rs.getInt("id_rol")));
        u.setActivo(rs.getBoolean("activo"));
        u.setFechaCreacion(fechaHora(rs, "fecha_creacion"));
        u.setFechaFinalizacion(fecha(rs, "fecha_finalizacion"));
        u.setIntentosFallidos(rs.getInt("intentos_fallidos"));
        u.setBloqueadoHasta(fechaHora(rs, "bloqueado_hasta"));
        return u;
    }
}
