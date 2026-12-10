package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.ProveedorDAO;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.FiltroConsulta;
import ec.trofeossanchez.sgc.modelo.Proveedor;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Colega "Proveedores": registrar proveedor (RF-PROV-01). Las categorías
 * activas las obtiene a través del mediador, sin conocer al módulo Categorías.
 */
public class ProveedorServicio extends ServicioBase {

    /** Lista predefinida de ciudades del Ecuador (RF-PROV-01). */
    public static final List<String> CIUDADES = List.of(
            "Ambato", "Babahoyo", "Cuenca", "Esmeraldas", "Guaranda", "Guayaquil", "Ibarra", "Latacunga",
            "Loja", "Machala", "Manta", "Nueva Loja", "Portoviejo", "Puyo", "Quito", "Riobamba",
            "Santo Domingo", "Tena");

    private final ProveedorDAO proveedorDAO;

    public ProveedorServicio(MediadorSGC mediador, ConexionBD conexionBD, ProveedorDAO proveedorDAO) {
        super(mediador, conexionBD);
        this.proveedorDAO = proveedorDAO;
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
        p.setRazonSocial(Validador.limpiar(p.getRazonSocial()));
        p.setDireccion(Validador.limpiar(p.getDireccion()));
        p.setCiudad(Validador.limpiar(p.getCiudad()));
        p.setTelefono(Validador.limpiar(p.getTelefono()));

        if (Validador.vacio(p.getRuc()) || Validador.vacio(p.getRazonSocial()) || Validador.vacio(p.getDireccion())
                || Validador.vacio(p.getTelefono()) || p.getIdCategoria() <= 0) {
            throw new ValidacionException("Complete los campos obligatorios: RUC, razón social, dirección, ciudad, teléfono y categoría.");
        }
        if (Validador.vacio(p.getCiudad())) {
            throw new ValidacionException("El campo ciudad es obligatorio.");
        }
        if (!CIUDADES.contains(p.getCiudad())) {
            throw new ValidacionException("Seleccione una ciudad de la lista.");
        }
        if (!Validador.rucValido(p.getRuc())) {
            throw new ValidacionException("RUC inválido");
        }
        if (!Validador.telefonoValido(p.getTelefono())) {
            throw new ValidacionException("Formato de teléfono inválido (0XXXXXXXXX).");
        }
        if (p.getRazonSocial().length() > 150 || p.getDireccion().length() > 200) {
            throw new ValidacionException("La razón social admite 150 caracteres y la dirección 200.");
        }
        enTransaccion(c -> {
            if (proveedorDAO.existeRuc(c, p.getRuc())) {
                throw new ValidacionException("RUC ya registrado");
            }
            if (!mediador.categoriaActiva(c, p.getIdCategoria())) {
                throw new ValidacionException("Seleccione una categoría activa.");
            }
            p.setId(proveedorDAO.insertar(c, p));
            return null;
        });
        notificar(Evento.PROVEEDOR_REGISTRADO, actor, p.getRuc() + " · " + p.getRazonSocial());
    }
}
