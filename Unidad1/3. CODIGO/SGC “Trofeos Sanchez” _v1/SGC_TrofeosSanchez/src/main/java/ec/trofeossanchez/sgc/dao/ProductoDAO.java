package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de productos (RF-PROD-01 a RF-PROD-05). */
public class ProductoDAO extends BaseDAO {

    private static final String SELECT =
            "SELECT p.id_producto, p.codigo, p.nombre, p.id_categoria, c.nombre AS categoria, "
            + " p.precio_unitario, p.activo "
            + "FROM Producto p JOIN Categoria c ON c.id_categoria = p.id_categoria";

    public ProductoDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    /** Busca por id; null si no existe. */
    public Producto buscarPorId(int id) throws SQLException {
        try (Connection c = abrir()) {
            return buscarPorId(c, id);
        }
    }

    public Producto buscarPorId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + " WHERE p.id_producto = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Producto> listar(FiltroConsulta f) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (f.getTexto() != null && !f.getTexto().isBlank()) {
            sql.append(" AND p.nombre LIKE ?");
            params.add(like(f.getTexto()));
        }
        if (f.getIdCategoria() != null) {
            sql.append(" AND p.id_categoria = ?");
            params.add(f.getIdCategoria());
        }
        if ("activo".equals(f.getEstado())) {
            sql.append(" AND p.activo = 1");
        }
        sql.append(" ORDER BY p.nombre ASC");
        List<Producto> lista = new ArrayList<>();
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

    /** RF-PROD-01 CA-02: el código no puede repetirse. */
    public boolean existeCodigo(Connection c, String codigo) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Producto WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertar(Connection c, Producto p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Producto (codigo, nombre, id_categoria, precio_unitario) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setInt(3, p.getIdCategoria());
            ps.setBigDecimal(4, p.getPrecioUnitario());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Productos activos (detalle de factura, RF-FAC-01). */
    public List<Producto> listarActivos() throws SQLException {
        FiltroConsulta f = new FiltroConsulta();
        f.setEstado("activo");
        return listar(f);
    }

    public boolean estaActivo(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Producto WHERE id_producto = ? AND activo = 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** RF-PROD-02: el código no se incluye porque no es editable. */
    public void actualizar(Connection c, Producto p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Producto SET nombre=?, id_categoria=?, precio_unitario=? WHERE id_producto=?")) {
            ps.setString(1, p.getNombre());
            ps.setInt(2, p.getIdCategoria());
            ps.setBigDecimal(3, p.getPrecioUnitario());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    /** Baja lógica (RF-PROD-05): conserva el registro y su historial. */
    public void inactivar(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Producto SET activo = 0 WHERE id_producto = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Cuántos pertenecen a la categoría (RF-CAT-05 solo activos, RF-CAT-06 todos). */
    public int contarPorCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM Producto WHERE id_categoria = ?"
                + (soloActivos ? " AND activo = 1" : ""))) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id_producto"));
        p.setCodigo(rs.getString("codigo"));
        p.setNombre(rs.getString("nombre"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setCategoria(rs.getString("categoria"));
        p.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        p.setActivo(rs.getBoolean("activo"));
        return p;
    }
}
