package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.ProveedorDAO;
import ec.trofeossanchez.sgc.iterador.ColeccionProveedores;
import ec.trofeossanchez.sgc.iterador.ResumenProveedores;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Proveedor;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Colega "Proveedores": registrar, modificar, filtrar, panel de control e
 * inactivar (RF-PROV-01 a RF-PROV-05).
 * <ul>
 *   <li><b>Iterator</b>: el panel se calcula recorriendo {@link ColeccionProveedores}.</li>
 *   <li><b>Mediator</b>: consulta al mediador las categorías activas y si el
 *       proveedor tiene saldo pendiente; no conoce a Categorías ni a Facturas.</li>
 * </ul>
 */
public class ProveedorServicio extends ServicioBase {

    /** Lista predefinida de ciudades del Ecuador (RF-PROV-01). */
    public static final List<String> CIUDADES = List.of(
            "Ambato", "Babahoyo", "Cuenca", "Esmeraldas", "Guaranda", "Guayaquil", "Ibarra", "Latacunga",
            "Loja", "Machala", "Manta", "Nueva Loja", "Portoviejo", "Puyo", "Quito", "Riobamba",
            "Santo Domingo", "Tena");

    public static final String MSG_BLOQUEO_INACTIVAR =
            "No se puede inactivar un proveedor con facturas con saldo pendiente";

    private static final String MSG_OBLIGATORIOS =
            "Complete los campos obligatorios: RUC, razón social, dirección, ciudad, teléfono y categoría.";

    private final ProveedorDAO proveedorDAO;

    public ProveedorServicio(MediadorSGC mediador, ConexionBD conexionBD, ProveedorDAO proveedorDAO) {
        super(mediador, conexionBD);
        this.proveedorDAO = proveedorDAO;
    }

    /** RF-PROV-03: filtros por razón social (parcial), categoría y estado. */
    public ColeccionProveedores consultar(FiltroConsulta filtro) throws SQLException {
        return new ColeccionProveedores(proveedorDAO.listar(filtro));
    }

    /** RF-PROV-04: métricas de los proveedores filtrados. */
    public ResumenProveedores resumen(ColeccionProveedores coleccion) {
        return ResumenProveedores.calcular(coleccion);
    }

    public Proveedor buscar(int id) throws SQLException {
        return proveedorDAO.buscarPorId(id);
    }

    public int contarPorCategoria(Connection c, int idCategoria, boolean soloActivos) throws SQLException {
        return proveedorDAO.contarPorCategoria(c, idCategoria, soloActivos);
    }

    public List<Proveedor> todos() throws SQLException {
        return proveedorDAO.listar(new FiltroConsulta());
    }

    public List<Proveedor> activos() throws SQLException {
        return proveedorDAO.listarActivos();
    }

    public boolean estaActivo(Connection c, int id) throws SQLException {
        return proveedorDAO.estaActivo(c, id);
    }

    public void registrar(Proveedor p, Usuario actor) throws ValidacionException, SQLException {
        p.setRuc(Validador.limpiar(p.getRuc()));
        if (Validador.vacio(p.getRuc())) {
            throw new ValidacionException(MSG_OBLIGATORIOS);
        }
        validarEditables(p);
        if (!Validador.rucValido(p.getRuc())) {
            throw new ValidacionException("RUC inválido");
        }
        enTransaccion(c -> {
            if (proveedorDAO.existeRuc(c, p.getRuc())) {
                throw new ValidacionException("RUC ya registrado");
            }
            exigirCategoriaActiva(c, p);
            p.setId(proveedorDAO.insertar(c, p));
            return null;
        });
        notificar(Evento.PROVEEDOR_REGISTRADO, actor, p.getRuc() + " · " + p.getRazonSocial());
    }

    /** RF-PROV-02: modifica todo menos el RUC, que se conserva aunque el formulario envíe otro. */
    public void modificar(Proveedor p, Usuario actor) throws ValidacionException, SQLException {
        validarEditables(p);
        enTransaccion(c -> {
            p.setRuc(existente(c, p.getId()).getRuc());
            exigirCategoriaActiva(c, p);
            proveedorDAO.actualizar(c, p);
            return null;
        });
        notificar(Evento.PROVEEDOR_MODIFICADO, actor, p.getRuc() + " · " + p.getRazonSocial());
    }

    /** RF-PROV-05: baja lógica, solo sin saldo pendiente. Sus facturas y pagos siguen visibles. */
    public void inactivar(int id, Usuario actor) throws ValidacionException, SQLException {
        Proveedor p = enTransaccion(c -> {
            Proveedor actual = existente(c, id);
            if (!actual.isActivo()) {
                throw new ValidacionException("El proveedor ya se encuentra inactivo.");
            }
            if (mediador.proveedorConSaldoPendiente(c, id)) {
                throw new ValidacionException(MSG_BLOQUEO_INACTIVAR);
            }
            proveedorDAO.inactivar(c, id);
            return actual;
        });
        notificar(Evento.PROVEEDOR_INACTIVADO, actor, p.getRuc() + " · " + p.getRazonSocial());
    }

    // ------------------------------------------------------------ Validaciones

    /** Reglas comunes al registro y a la modificación. */
    private static void validarEditables(Proveedor p) throws ValidacionException {
        p.setRazonSocial(Validador.limpiar(p.getRazonSocial()));
        p.setDireccion(Validador.limpiar(p.getDireccion()));
        p.setCiudad(Validador.limpiar(p.getCiudad()));
        p.setTelefono(Validador.limpiar(p.getTelefono()));
        if (Validador.vacio(p.getRazonSocial()) || Validador.vacio(p.getDireccion())
                || Validador.vacio(p.getTelefono()) || p.getIdCategoria() <= 0) {
            throw new ValidacionException(MSG_OBLIGATORIOS);
        }
        if (Validador.vacio(p.getCiudad())) {
            throw new ValidacionException("El campo ciudad es obligatorio.");
        }
        if (!CIUDADES.contains(p.getCiudad())) {
            throw new ValidacionException("Seleccione una ciudad de la lista.");
        }
        if (!Validador.telefonoValido(p.getTelefono())) {
            throw new ValidacionException("Formato de teléfono inválido (0XXXXXXXXX).");
        }
        if (p.getRazonSocial().length() > 150 || p.getDireccion().length() > 200) {
            throw new ValidacionException("La razón social admite 150 caracteres y la dirección 200.");
        }
    }

    private void exigirCategoriaActiva(Connection c, Proveedor p) throws ValidacionException, SQLException {
        if (!mediador.categoriaActiva(c, p.getIdCategoria())) {
            throw new ValidacionException("Seleccione una categoría activa.");
        }
    }

    private Proveedor existente(Connection c, int id) throws ValidacionException, SQLException {
        Proveedor p = proveedorDAO.buscarPorId(c, id);
        if (p == null) {
            throw new ValidacionException("El proveedor no existe.");
        }
        return p;
    }
}
