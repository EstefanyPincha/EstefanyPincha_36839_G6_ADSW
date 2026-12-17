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
        int vencidas;
        try (Connection c = conexionBD.getConexion()) {
            vencidas = usuarioDAO.inactivarVencidas(c);
        }
        if (vencidas > 0) {
            notificar(Evento.USUARIO_INACTIVADO, null, vencidas + " cuenta(s) por fecha de finalización cumplida");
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
            throw new ValidacionException(Validador.MSG_CLAVE);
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

    /**
     * RF-SIS-04: el usuario autenticado edita nombre, correo y teléfono de su
     * propio perfil. Devuelve los datos guardados; el resto de la cuenta no cambia.
     */
    public Usuario actualizarPerfil(Usuario datos, Usuario actor) throws ValidacionException, SQLException {
        limpiar(datos);
        if (Validador.vacio(datos.getNombre())) {
            throw new ValidacionException("El campo nombre es obligatorio.");
        }
        if (Validador.vacio(datos.getCorreo())) {
            throw new ValidacionException("El campo correo electrónico es obligatorio.");
        }
        if (datos.getNombre().length() > 100 || datos.getCorreo().length() > 120) {
            throw new ValidacionException("El nombre admite 100 caracteres y el correo electrónico 120.");
        }
        if (!Validador.correoValido(datos.getCorreo())) {
            throw new ValidacionException("Correo electrónico inválido");
        }
        if (datos.getTelefono() != null && !Validador.telefonoValido(datos.getTelefono())) {
            throw new ValidacionException("Formato de teléfono inválido (0XXXXXXXXX).");
        }
        Usuario guardado = enTransaccion(c -> {
            if (usuarioDAO.existeCorreo(c, datos.getCorreo(), actor.getId())) {
                throw new ValidacionException("El correo electrónico ya está registrado en otra cuenta.");
            }
            usuarioDAO.actualizarPerfil(c, actor.getId(), datos.getNombre(), datos.getCorreo(), datos.getTelefono());
            return usuarioDAO.buscarPorId(c, actor.getId());
        });
        guardado.setPasswordHash(null); // el hash no viaja a la sesión
        notificar(Evento.PERFIL_MODIFICADO, guardado, "Nombre, correo o teléfono de su propio perfil");
        return guardado;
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
