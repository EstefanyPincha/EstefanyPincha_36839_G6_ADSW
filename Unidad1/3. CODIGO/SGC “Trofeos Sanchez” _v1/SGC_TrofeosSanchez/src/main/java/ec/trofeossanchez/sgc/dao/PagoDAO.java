package ec.trofeossanchez.sgc.dao;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Pago;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Types;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Consulta de pagos: rango de fechas, proveedor y estado (RF-PAG-02).
 * El estado es siempre el de la factura asociada (el pago no tiene estado propio).
 * Las facturas sin pagos aparecen como una fila con su saldo pendiente.
 */
public class PagoDAO extends BaseDAO {

    private static final java.util.Set<String> ESTADOS = java.util.Set.of("Pendiente", "Parcial", "Pagada");

    public PagoDAO(ConexionBD conexionBD) {
        super(conexionBD);
    }

    public List<Pago> listar(FiltroConsulta f) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_pago, p.evidencia_ruta, v.id_factura, v.numero, v.proveedor, p.monto, p.fecha_pago, p.forma_pago, "
                + " v.saldo, v.estado "
                + "FROM vw_FacturaResumen v LEFT JOIN Pago p ON p.id_factura = v.id_factura "
                + "WHERE 1=1");
        List<Object> params = new ArrayList<>();
        // Fecha de pago; para facturas sin pagos se usa su fecha de emisión
        if (f.getDesde() != null) {
            sql.append(" AND COALESCE(p.fecha_pago, v.fecha_emision) >= ?");
            params.add(f.getDesde());
        }
        if (f.getHasta() != null) {
            sql.append(" AND COALESCE(p.fecha_pago, v.fecha_emision) <= ?");
            params.add(f.getHasta());
        }
        if (f.getIdProveedor() != null) {
            sql.append(" AND v.id_proveedor = ?");
            params.add(f.getIdProveedor());
        }
        if (f.getEstado() != null && ESTADOS.contains(f.getEstado())) {
            sql.append(" AND v.estado = ?");
            params.add(f.getEstado());
        }
        sql.append(" ORDER BY COALESCE(p.fecha_pago, v.fecha_emision) DESC, v.id_factura DESC");
        List<Pago> lista = new ArrayList<>();
        try (Connection c = abrir(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            asignar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pago p = new Pago();
                    int idPago = rs.getInt("id_pago");
                    p.setIdPago(rs.wasNull() ? null : idPago);
                    p.setIdFactura(rs.getInt("id_factura"));
                    p.setNumeroFactura(rs.getString("numero"));
                    p.setProveedor(rs.getString("proveedor"));
                    p.setMonto(rs.getBigDecimal("monto"));
                    p.setFechaPago(fecha(rs, "fecha_pago"));
                    p.setFormaPago(rs.getString("forma_pago"));
                    p.setSaldoFactura(rs.getBigDecimal("saldo"));
                    p.setEstadoFactura(rs.getString("estado"));
                    p.setEvidenciaRuta(rs.getString("evidencia_ruta"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /** RF-PAG-01: inserta el pago dentro de la transacción del servicio. */
    public int insertar(Connection c, Pago p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO Pago (id_factura, monto, fecha_pago, forma_pago, num_transferencia, num_documento, num_cheque) "
                + "VALUES (?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdFactura());
            ps.setBigDecimal(2, p.getMonto());
            ps.setDate(3, Date.valueOf(p.getFechaPago()));
            ps.setString(4, p.getFormaPago());
            texto(ps, 5, p.getNumTransferencia());
            texto(ps, 6, p.getNumDocumento());
            texto(ps, 7, p.getNumCheque());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void actualizarEvidencia(Connection c, int idPago, String ruta) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Pago SET evidencia_ruta = ? WHERE id_pago = ?")) {
            ps.setString(1, ruta);
            ps.setInt(2, idPago);
            ps.executeUpdate();
        }
    }

    public String rutaEvidencia(int idPago) throws SQLException {
        try (Connection c = abrir();
             PreparedStatement ps = c.prepareStatement("SELECT evidencia_ruta FROM Pago WHERE id_pago = ?")) {
            ps.setInt(1, idPago);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    /** Número de pagos registrados de una factura (RF-FAC-02: bloqueo de total y proveedor). */
    public int contarPorFactura(Connection c, int idFactura) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM Pago WHERE id_factura = ?")) {
            ps.setInt(1, idFactura);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void texto(PreparedStatement ps, int i, String valor) throws SQLException {
        if (valor == null || valor.isBlank()) {
            ps.setNull(i, Types.VARCHAR);
        } else {
            ps.setString(i, valor.trim());
        }
    }
}
