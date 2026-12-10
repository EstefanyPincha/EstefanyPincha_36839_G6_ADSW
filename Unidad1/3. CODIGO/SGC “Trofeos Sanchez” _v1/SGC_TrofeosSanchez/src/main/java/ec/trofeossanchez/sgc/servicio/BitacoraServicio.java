package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.BitacoraDAO;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.RegistroBitacora;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Colega "Bitácora" (RNF-07). Ningún otro servicio lo llama directamente:
 * el mediador le reenvía los eventos que deben auditarse.
 */
public class BitacoraServicio extends ServicioBase {

    private static final Logger LOG = Logger.getLogger(BitacoraServicio.class.getName());

    private final BitacoraDAO bitacoraDAO;

    public BitacoraServicio(MediadorSGC mediador, ConexionBD conexionBD, BitacoraDAO bitacoraDAO) {
        super(mediador, conexionBD);
        this.bitacoraDAO = bitacoraDAO;
    }

    /** Registra una acción. Un fallo de auditoría se informa en el log, sin interrumpir al usuario. */
    public void registrar(Usuario actor, String accion, String detalle) {
        Integer id = actor == null || actor.getId() <= 0 ? null : actor.getId();
        String login = actor == null ? null : actor.getUsuario();
        try {
            bitacoraDAO.registrar(id, login, accion, detalle);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "No se pudo registrar en la bitácora: " + accion, e);
        }
    }

    /** Consulta del Administrador (RNF-07 CA-03). */
    public List<RegistroBitacora> listarRecientes(int limite) throws SQLException {
        return bitacoraDAO.listarRecientes(limite);
    }
}
