package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Proveedor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de proveedores (RF-PROV-01 a RF-PROV-05). */
public class ProveedorDAO extends BaseDAO {

    private static final String SELECT =
            "SELECT v.id_proveedor, v.ruc, v.razon_social, v.direccion, v.ciudad, v.telefono, "
            + " v.id_categoria, c.nombre AS categoria, v.activo, "
            + " (SELECT COUNT(*) FROM Factura fa WHERE fa.id_proveedor = v.id_proveedor) AS num_facturas "
            + "FROM Proveedor v JOIN Categoria c ON c.id_categoria = v.id_categoria";

    public ProveedorDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    /** Busca por id; null si no existe. */
    public Proveedor buscarPorId(int id) throws SQLException {
        try (Connection c = abrir()) {
            return buscarPorId(c, id);
        }
    }

    public Proveedor buscarPorId(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + " WHERE v.id_proveedor = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Proveedor> listar(FiltroConsulta f) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (f.getTexto() != null && !f.getTexto().isBlank()) {
            sql.append(" AND v.razon_social LIKE ?");
            params.add(like(f.getTexto()));
        }
        if (f.getIdCategoria() != null) {
            sql.append(" AND v.id_categoria = ?");
            params.add(f.getIdCategoria());
        }
        if ("activo".equals(f.getEstado()) || "inactivo".equals(f.getEstado())) {
            sql.append(" AND v.activo = ?");
            params.add("activo".equals(f.getEstado()));
        }
        sql.append(" ORDER BY v.razon_social ASC");
        List<Proveedor> lista = new ArrayList<>();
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

    /** RF-PROV-01 CA-03: el RUC no puede repetirse. */
    public boolean existeRuc(Connection c, String ruc) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Proveedor WHERE ruc = ?")) {
            ps.setString(1, ruc);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertar(Connection c, Proveedor p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Proveedor (ruc, razon_social, direccion, ciudad, telefono, id_categoria) VALUES (?,?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getRuc());
            ps.setString(2, p.getRazonSocial());
            ps.setString(3, p.getDireccion());
            ps.setString(4, p.getCiudad());
            ps.setString(5, p.getTelefono());
            ps.setInt(6, p.getIdCategoria());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Proveedores activos (combo de la factura, RF-FAC-01). */
    public List<Proveedor> listarActivos() throws SQLException {
        FiltroConsulta f = new FiltroConsulta();
        f.setEstado("activo");
        return listar(f);
    }

    public boolean estaActivo(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM Proveedor WHERE id_proveedor = ? AND activo = 1")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** RF-PROV-02: el RUC no se incluye porque no es editable. */
    public void actualizar(Connection c, Proveedor p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Proveedor SET razon_social=?, direccion=?, ciudad=?, telefono=?, id_categoria=? WHERE id_proveedor=?")) {
            ps.setString(1, p.getRazonSocial());
            ps.setString(2, p.getDireccion());
            ps.setString(3, p.getCiudad());
            ps.setString(4, p.getTelefono());
            ps.setInt(5, p.getIdCategoria());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    /** Baja lógica (RF-PROV-05): conserva el registro y su historial. */
    public void inactivar(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Proveedor SET activo = 0 WHERE id_proveedor = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Cuántos pertenecen a la categoría (RF-CAT-05 solo activos, RF-CAT-06 todos). */
    public int contarPorCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM Proveedor WHERE id_categoria = ?"
                + (soloActivos ? " AND activo = 1" : ""))) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static Proveedor mapear(ResultSet rs) throws SQLException {
        Proveedor p = new Proveedor();
        p.setId(rs.getInt("id_proveedor"));
        p.setRuc(rs.getString("ruc"));
        p.setRazonSocial(rs.getString("razon_social"));
        p.setDireccion(rs.getString("direccion"));
        p.setCiudad(rs.getString("ciudad"));
        p.setTelefono(rs.getString("telefono"));
        p.setIdCategoria(rs.getInt("id_categoria"));
        p.setCategoria(rs.getString("categoria"));
        p.setActivo(rs.getBoolean("activo"));
        p.setNumFacturas(rs.getInt("num_facturas"));
        return p;
    }
}
