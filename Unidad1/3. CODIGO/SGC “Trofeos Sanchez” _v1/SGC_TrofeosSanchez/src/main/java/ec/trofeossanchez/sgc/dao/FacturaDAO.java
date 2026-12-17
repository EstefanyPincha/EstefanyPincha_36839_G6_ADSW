package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.DetalleFactura;
import ec.trofeossanchez.sgc.modelo.Factura;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de facturas y su detalle (RF-FAC-01 a RF-FAC-04).
 * <p>
 * El filtro por estado NO se resuelve aquí: la consulta devuelve las facturas
 * del rango de fechas y proveedor, y el estado se filtra recorriéndolas con
 * un iterador (patrón Iterator, ver {@code ColeccionFacturas}).
 */
public class FacturaDAO extends BaseDAO {

    private static final String SELECT =
            "SELECT id_factura, numero, fecha_emision, fecha_vencimiento, id_proveedor, proveedor, "
            + "total, pagado, saldo, estado FROM vw_FacturaResumen";

    public FacturaDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    /** Facturas por rango de fechas y proveedor, ordenadas por fecha descendente. */
    public List<Factura> listar(FiltroConsulta f) throws SQLException {
        try (Connection c = abrir()) {
            return listar(c, f);
        }
    }

    public List<Factura> listar(Connection c, FiltroConsulta f) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (f.getDesde() != null) {
            sql.append(" AND fecha_emision >= ?");
            params.add(f.getDesde());
        }
        if (f.getHasta() != null) {
            sql.append(" AND fecha_emision <= ?");
            params.add(f.getHasta());
        }
        if (f.getIdProveedor() != null) {
            sql.append(" AND id_proveedor = ?");
            params.add(f.getIdProveedor());
        }
        sql.append(" ORDER BY fecha_emision DESC, id_factura DESC");
        List<Factura> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            asignar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    /** Factura con sus ítems de detalle (para modificarla). */
    public Factura buscarConDetalle(int id) throws SQLException {
        try (Connection c = abrir()) {
            Factura fa;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT v.*, f.pdf_ruta FROM vw_FacturaResumen v JOIN Factura f ON f.id_factura = v.id_factura "
                    + "WHERE v.id_factura = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    fa = mapear(rs);
                    fa.setPdfRuta(rs.getString("pdf_ruta"));
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT d.id_producto, p.codigo, p.nombre, d.cantidad, d.precio_unitario "
                    + "FROM DetalleFactura d JOIN Producto p ON p.id_producto = d.id_producto "
                    + "WHERE d.id_factura = ? ORDER BY d.id_detalle")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        DetalleFactura d = new DetalleFactura();
                        d.setIdProducto(rs.getInt("id_producto"));
                        d.setProducto(rs.getString("codigo") + " · " + rs.getString("nombre"));
                        d.setCantidad(rs.getInt("cantidad"));
                        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                        fa.getDetalles().add(d);
                    }
                }
            }
            return fa;
        }
    }

    public String rutaPdf(int id) throws SQLException {
        try (Connection c = abrir();
             PreparedStatement ps = c.prepareStatement("SELECT pdf_ruta FROM Factura WHERE id_factura = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** RF-FAC-01 CA-02: mismo número para el mismo proveedor. */
    public boolean existeNumero(Connection c, String numero, int idProveedor, int excluirId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM Factura WHERE numero = ? AND id_proveedor = ? AND id_factura <> ?")) {
            ps.setString(1, numero);
            ps.setInt(2, idProveedor);
            ps.setInt(3, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** RF-PROD-05: ¿algún detalle de factura usa el producto? */
    public boolean existeProducto(Connection c, int idProducto) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT TOP 1 1 FROM DetalleFactura WHERE id_producto = ?")) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insertar(Connection c, Factura f) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Factura (numero, fecha_emision, fecha_vencimiento, id_proveedor, total) VALUES (?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getNumero());
            ps.setDate(2, Date.valueOf(f.getFechaEmision()));
            setFechaVencimiento(ps, 3, f);
            ps.setInt(4, f.getIdProveedor());
            ps.setBigDecimal(5, f.getTotal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void actualizar(Connection c, Factura f) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE Factura SET numero=?, fecha_emision=?, fecha_vencimiento=?, id_proveedor=?, total=? WHERE id_factura=?")) {
            ps.setString(1, f.getNumero());
            ps.setDate(2, Date.valueOf(f.getFechaEmision()));
            setFechaVencimiento(ps, 3, f);
            ps.setInt(4, f.getIdProveedor());
            ps.setBigDecimal(5, f.getTotal());
            ps.setInt(6, f.getId());
            ps.executeUpdate();
        }
    }

    /** Reemplaza todos los ítems de detalle de la factura (dentro de la transacción). */
    public void guardarDetalles(Connection c, int idFactura, List<DetalleFactura> detalles) throws SQLException {
        try (PreparedStatement del = c.prepareStatement("DELETE FROM DetalleFactura WHERE id_factura = ?")) {
            del.setInt(1, idFactura);
            del.executeUpdate();
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO DetalleFactura (id_factura, id_producto, cantidad, precio_unitario) VALUES (?,?,?,?)")) {
            for (DetalleFactura d : detalles) {
                ps.setInt(1, idFactura);
                ps.setInt(2, d.getIdProducto());
                ps.setInt(3, d.getCantidad());
                ps.setBigDecimal(4, d.getPrecioUnitario());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void actualizarPdf(Connection c, int idFactura, String ruta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Factura SET pdf_ruta = ? WHERE id_factura = ?")) {
            ps.setString(1, ruta);
            ps.setInt(2, idFactura);
            ps.executeUpdate();
        }
    }

    /**
     * Lee total y saldo de la factura bloqueando la fila hasta el fin de la
     * transacción, para que dos pagos simultáneos no superen el saldo (RNF-05).
     */
    public Factura saldoConBloqueo(Connection c, int idFactura) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT f.id_factura, f.numero, f.id_proveedor, f.fecha_emision, f.total, "
                + " ISNULL((SELECT SUM(p.monto) FROM Pago p WITH (UPDLOCK, HOLDLOCK) WHERE p.id_factura = f.id_factura), 0) AS pagado "
                + "FROM Factura f WITH (UPDLOCK, ROWLOCK) WHERE f.id_factura = ?")) {
            ps.setInt(1, idFactura);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Factura fa = new Factura();
                fa.setId(rs.getInt("id_factura"));
                fa.setNumero(rs.getString("numero"));
                fa.setIdProveedor(rs.getInt("id_proveedor"));
                fa.setFechaEmision(fecha(rs, "fecha_emision"));
                BigDecimal total = rs.getBigDecimal("total");
                BigDecimal pagado = rs.getBigDecimal("pagado");
                fa.setTotal(total);
                fa.setPagado(pagado);
                fa.setSaldo(total.subtract(pagado));
                return fa;
            }
        }
    }

    private static void setFechaVencimiento(PreparedStatement ps, int i, Factura f) throws SQLException {
        if (f.getFechaVencimiento() == null) {
            ps.setNull(i, Types.DATE);
        } else {
            ps.setDate(i, Date.valueOf(f.getFechaVencimiento()));
        }
    }

    private static Factura mapear(ResultSet rs) throws SQLException {
        Factura fa = new Factura();
        fa.setId(rs.getInt("id_factura"));
        fa.setNumero(rs.getString("numero"));
        fa.setFechaEmision(fecha(rs, "fecha_emision"));
        fa.setFechaVencimiento(fecha(rs, "fecha_vencimiento"));
        fa.setIdProveedor(rs.getInt("id_proveedor"));
        fa.setProveedor(rs.getString("proveedor"));
        fa.setTotal(rs.getBigDecimal("total"));
        fa.setPagado(rs.getBigDecimal("pagado"));
        fa.setSaldo(rs.getBigDecimal("saldo"));
        fa.setEstado(rs.getString("estado"));
        return fa;
    }
}
