package ec.trofeossanchez.sgc.servicio;

import ec.trofeossanchez.sgc.config.ConexionBD;
import ec.trofeossanchez.sgc.dao.UsuarioDAO;
import ec.trofeossanchez.sgc.mediador.Evento;
import ec.trofeossanchez.sgc.mediador.MediadorSGC;
import ec.trofeossanchez.sgc.modelo.Usuario;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Colega "Usuarios": caso de uso Gestionar Usuarios (RF-SIS-05).
 * Las contraseñas se guardan con bcrypt, factor de costo 10 (RNF-02).
 */
public class UsuarioServicio extends ServicioBase {

    public static final int COSTO_BCRYPT = 10;

    private final UsuarioDAO usuarioDAO;

    public UsuarioServicio(MediadorSGC mediador, ConexionBD conexionBD, UsuarioDAO usuarioDAO) {
        super(mediador, conexionBD);
        this.usuarioDAO = usuarioDAO;
    }

    public static String hash(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt(COSTO_BCRYPT));
    }

    /** Lista las cuentas; antes inactiva las que alcanzaron su fecha de finalización (CA-06). */
    public List<Usuario> listar() throws SQLException {
        try (Connection c = conexionBD.getConexion()) {
            usuarioDAO.inactivarVencidas(c);
        }
        return usuarioDAO.listar();
    }

    public Usuario buscar(int id) throws SQLException {
        return usuarioDAO.buscarPorId(id);
    }

    public void crear(Usuario u, String clave, Usuario actor) throws ValidacionException, SQLException {
        limpiar(u);
        validarComunes(u);
        if (!Validador.loginValido(u.getUsuario())) {
            throw new ValidacionException("El usuario debe tener de 3 a 30 caracteres (letras, números, punto o guion bajo).");
        }
        if (!Validador.claveValida(clave)) {
            throw new ValidacionException("La contraseña debe tener de 8 a 20 caracteres, con al menos una mayúscula, una minúscula y un número.");
        }
        if (u.getFechaFinalizacion() != null && !u.getFechaFinalizacion().isAfter(LocalDate.now())) {
            throw new ValidacionException("La fecha de finalización debe ser posterior a la fecha actual.");
        }
        u.setPasswordHash(hash(clave));
        enTransaccion(c -> {
            if (usuarioDAO.existeUsuario(c, u.getUsuario())) {
                throw new ValidacionException("El usuario '" + u.getUsuario() + "' ya existe.");
            }
            if (usuarioDAO.existeCorreo(c, u.getCorreo(), 0)) {
                throw new ValidacionException("El correo electrónico ya está registrado en otra cuenta.");
            }
            u.setId(usuarioDAO.insertar(c, u));
            return null;
        });
        notificar(Evento.USUARIO_CREADO, actor, "Cuenta " + u.getUsuario() + " (" + u.getRol().getNombre() + ")");
    }

    public void actualizar(Usuario u, Usuario actor) throws ValidacionException, SQLException {
        limpiar(u);
        validarComunes(u);
        enTransaccion(c -> {
            Usuario actual = usuarioDAO.buscarPorUsuario(c, u.getUsuario());
            if (actual == null || actual.getId() != u.getId()) {
                throw new ValidacionException("La cuenta que intenta modificar no existe.");
            }
            if (usuarioDAO.existeCorreo(c, u.getCorreo(), u.getId())) {
                throw new ValidacionException("El correo electrónico ya está registrado en otra cuenta.");
            }
            if (actor != null && actor.getId() == u.getId() && u.getRol() != actual.getRol()) {
                throw new ValidacionException("No puede cambiar el rol de su propia cuenta.");
            }
            usuarioDAO.actualizar(c, u);
            if (u.getFechaFinalizacion() != null && !u.getFechaFinalizacion().isAfter(LocalDate.now())) {
                usuarioDAO.cambiarEstado(c, u.getId(), false);
            }
            return null;
        });
        notificar(Evento.USUARIO_MODIFICADO, actor, "Cuenta " + u.getUsuario());
    }

    public void inactivar(int id, Usuario actor) throws ValidacionException, SQLException {
        if (actor != null && actor.getId() == id) {
            throw new ValidacionException("No puede inactivar su propia cuenta.");
        }
        Usuario u = usuarioDAO.buscarPorId(id);
        if (u == null) {
            throw new ValidacionException("La cuenta no existe.");
        }
        enTransaccion(c -> {
            usuarioDAO.cambiarEstado(c, id, false);
            return null;
        });
        notificar(Evento.USUARIO_INACTIVADO, actor, "Cuenta " + u.getUsuario());
    }

    private static void limpiar(Usuario u) {
        u.setNombre(Validador.limpiar(u.getNombre()));
        u.setUsuario(Validador.limpiar(u.getUsuario()));
        u.setCorreo(Validador.limpiar(u.getCorreo()));
        String tel = Validador.limpiar(u.getTelefono());
        u.setTelefono(Validador.vacio(tel) ? null : tel);
    }

    private static void validarComunes(Usuario u) throws ValidacionException {
        if (Validador.vacio(u.getNombre()) || Validador.vacio(u.getUsuario()) || Validador.vacio(u.getCorreo())
                || u.getRol() == null) {
            throw new ValidacionException("Complete los campos obligatorios: nombre, usuario, correo y rol.");
        }
        if (u.getNombre().length() > 100) {
            throw new ValidacionException("El nombre no puede superar 100 caracteres.");
        }
        if (!Validador.correoValido(u.getCorreo())) {
            throw new ValidacionException("Formato de correo inválido (usuario@dominio).");
        }
        if (u.getTelefono() != null && !Validador.telefonoValido(u.getTelefono())) {
            throw new ValidacionException("Formato de teléfono inválido (0XXXXXXXXX).");
        }
    }
}
