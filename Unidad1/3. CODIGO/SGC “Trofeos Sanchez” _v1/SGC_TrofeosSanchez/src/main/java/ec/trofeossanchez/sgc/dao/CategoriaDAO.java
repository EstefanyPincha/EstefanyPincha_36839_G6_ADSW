package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.Categoria;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de categorías (RF-CAT-01 a RF-CAT-06). */
public class CategoriaDAO extends BaseDAO {

    private static final String SELECT =
            "SELECT c.id_categoria, c.codigo, c.nombre, c.activo, "
            + " (SELECT COUNT(*) FROM Producto p WHERE p.id_categoria = c.id_categoria) AS num_productos, "
            + " (SELECT COUNT(*) FROM Proveedor v WHERE v.id_categoria = c.id_categoria) AS num_proveedores "
            + "FROM Categoria c";

    public CategoriaDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    /** Busca por id; null si no existe. */
    public Categoria buscarPorId(int id) throws SQLException {
        try (Connection c = abrir()) {
            return buscarPorId(c, id);
        }
    }

    public Categoria buscarPorId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + " WHERE c.id_categoria = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Categoria> listar(FiltroConsulta f) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (f.getTexto() != null && !f.getTexto().isBlank()) {
            sql.append(" AND c.nombre LIKE ?");
            params.add(like(f.getTexto()));
        }
        if ("activo".equals(f.getEstado()) || "inactivo".equals(f.getEstado())) {
            sql.append(" AND c.activo = ?");
            params.add("activo".equals(f.getEstado()));
        }
        sql.append(" ORDER BY c.nombre");
        List<Categoria> lista = new ArrayList<>();
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            asignar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** RF-CAT-01 CA-02 y RF-CAT-02 CA-01: el nombre no se repite (sin distinguir mayúsculas). */
    public boolean existeNombre(Connection c, String nombre, int excluirId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Categoria WHERE UPPER(nombre) = UPPER(?) AND id_categoria <> ?")) {
            ps.setString(1, nombre);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Inserta y devuelve el código generado automáticamente por la BD (CAT-NNN). */
    public String insertar(Connection c, String nombre) throws SQLException {
        int id;
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO Categoria (nombre) VALUES (?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                id = rs.getInt(1);
            }
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT codigo FROM Categoria WHERE id_categoria = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }

    /** Categorías activas (combos de proveedor y producto). */
    public List<Categoria> listarActivas() throws SQLException {
        FiltroConsulta f = new FiltroConsulta();
        f.setEstado("activo");
        return listar(f);
    }

    public boolean estaActiva(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Categoria WHERE id_categoria = ? AND activo = 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void actualizarNombre(Connection c, int id, String nombre) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Categoria SET nombre = ? WHERE id_categoria = ?")) {
            ps.setString(1, nombre);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /** Baja lógica (RF-CAT-05): conserva el registro y su historial. */
    public void inactivar(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Categoria SET activo = 0 WHERE id_categoria = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Baja física (RF-CAT-06): permanente. Las claves foráneas impiden borrar una categoría con asociados. */
    public void eliminar(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM Categoria WHERE id_categoria = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static Categoria mapear(ResultSet rs) throws SQLException {
        Categoria cat = new Categoria();
        cat.setId(rs.getInt("id_categoria"));
        cat.setCodigo(rs.getString("codigo"));
        cat.setNombre(rs.getString("nombre"));
        cat.setActivo(rs.getBoolean("activo"));
        cat.setNumProductos(rs.getInt("num_productos"));
        cat.setNumProveedores(rs.getInt("num_proveedores"));
        return cat;
    }
}
